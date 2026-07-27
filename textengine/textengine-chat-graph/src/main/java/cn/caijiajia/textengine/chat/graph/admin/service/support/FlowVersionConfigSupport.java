package cn.caijiajia.textengine.chat.graph.admin.service.support;

import cn.caijiajia.textengine.chat.graph.admin.parse.FlowDefinitionParser;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.FlowStatistics;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.FlowParseResult;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ParseResult;
import cn.caijiajia.textengine.chat.graph.admin.parse.visitor.ReferenceVisitor;
import cn.caijiajia.textengine.chat.graph.dao.FlowReferenceRepository;
import cn.caijiajia.textengine.chat.graph.dao.FlowStatisticRepository;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowReference;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowStatistic;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersion;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 流程版本配置服务实现。
 * <p>
 * 负责流程版本配置的解析、统计收集和引用关系管理。
 *
 * @author wuyongle
 * @date 2026-05-13
 */
@Slf4j
@Service
public class FlowVersionConfigSupport {

    @Autowired
    private FlowStatisticRepository flowStatisticRepository;

    @Autowired
    private FlowReferenceRepository flowReferenceRepository;

    @Autowired
    private FlowDefinitionParser flowDefinitionParser;


    public ParseResult<FlowConfigMetaData> parseAndSaveMetadata(FlowVersion version, String configContent, String operator) {
        String flowCode = version.getFlowCode();

        // 1. 调用 Parser 解析配置
        ParseResult<FlowParseResult> parseResult = flowDefinitionParser.parse(flowCode, configContent);
        if (!parseResult.isValid()) {
            log.warn("版本配置校验失败，flowCode={}, version={}, errors={}",
                    flowCode, version.getVersion(), parseResult.getErrors().size());
            return ParseResult.failure(parseResult.getErrors());
        }

        FlowParseResult data = parseResult.getData();

        // 2. 删除旧的统计数据和引用数据
        clearMetaData(version);

        // 3. 写入新的统计数据
        List<FlowStatistic> flowStatistics = data.getFlowStatistics().toFlowStatistics(
                version.getTenantCode(), flowCode, version.getVersion(), operator);
        if (!flowStatistics.isEmpty()) {
            flowStatisticRepository.saveAll(flowStatistics);
        }

        // 4. 写入新的引用数据
        List<ReferenceVisitor.ReferenceInfo> references = data.getReferences();
        if (!references.isEmpty()) {
            List<FlowReference> flowReferences = new ArrayList<>();
            for (ReferenceVisitor.ReferenceInfo ref : references) {
                FlowReference flowReference = FlowReference.builder()
                        .tenantCode(version.getTenantCode())
                        .refType(ref.getRefType())
                        .targetCode(ref.getTargetCode())
                        .sourceCode(flowCode)
                        .sourceVersion(version.getVersion())
                        .nodeCode(ref.getNodeCode())
                        .createdBy(operator)
                        .updatedBy(operator)
                        .createdAt(new Date())
                        .updatedAt(new Date())
                        .build();
                flowReferences.add(flowReference);
            }
            flowReferenceRepository.saveAll(flowReferences);
        }

        log.info("版本配置已解析保存，flowCode={}, version={}, apiRefs={}, subFlowRefs={}",
                flowCode, version.getVersion(),
                references.stream().filter(r -> "API".equals(r.getRefType())).count(),
                references.stream().filter(r -> "SUB_FLOW".equals(r.getRefType())).count());

        FlowConfigMetaData flowConfigMetaData = FlowConfigMetaData.builder()
                .definitionContent(data.getDefinitionContent())
                .flowStatistics(data.getFlowStatistics())
                .references(data.getReferences())
                .build();
        return ParseResult.success(flowConfigMetaData);
    }


    public void clearMetaData(FlowVersion version) {
        String flowCode = version.getFlowCode();
        Integer versionNum = version.getVersion();
        flowStatisticRepository.deleteByFlowCodeAndVersion(flowCode, versionNum);
        flowReferenceRepository.deleteBySourceCodeAndVersion(flowCode, versionNum);
    }

    /**
     * 复制统计数据到新版本。
     * <p>
     * 将源版本的统计数据复制到目标版本，包括所有统计类型和引用关系。
     *
     * @param sourceVersion    源版本
     * @param targetVersionNum  目标版本号
     * @param operator      操作人
     */
    public void copyMetaData(FlowVersion sourceVersion, int targetVersionNum, String operator) {
        // 复制统计数据
        List<FlowStatistic> sourceStats = flowStatisticRepository.findByFlowCodeAndVersion(sourceVersion.getFlowCode(), sourceVersion.getVersion());
        if (sourceStats != null && !sourceStats.isEmpty()) {
            Date now = new Date();
            for (FlowStatistic source : sourceStats) {
                FlowStatistic target = FlowStatistic.builder()
                        .tenantCode(source.getTenantCode())
                        .flowCode(source.getFlowCode())
                        .version(targetVersionNum)
                        .statType(source.getStatType())
                        .statData(source.getStatData())
                        .createdBy(operator)
                        .updatedBy(operator)
                        .createdAt(now)
                        .updatedAt(now)
                        .build();
                flowStatisticRepository.save(target);
            }
        }

        // 复制引用关系
        List<FlowReference> sourceRefs = flowReferenceRepository.findBySourceCodeAndVersion(sourceVersion.getFlowCode(), sourceVersion.getVersion());
        if (sourceRefs != null && !sourceRefs.isEmpty()) {
            Date now = new Date();
            for (FlowReference source : sourceRefs) {
                FlowReference target = FlowReference.builder()
                        .tenantCode(source.getTenantCode())
                        .refType(source.getRefType())
                        .targetCode(source.getTargetCode())
                        .sourceCode(source.getSourceCode())
                        .sourceVersion(targetVersionNum)
                        .nodeCode(source.getNodeCode())
                        .createdBy(operator)
                        .updatedBy(operator)
                        .createdAt(now)
                        .updatedAt(now)
                        .build();
                flowReferenceRepository.save(target);
            }
        }

        log.info("版本元数据已复制，flowCode={}, from={}, to={}", sourceVersion.getFlowCode(), sourceVersion.getVersion(), targetVersionNum);
    }

    /**
     * 流程配置解析数据。
     * <p>
     * 包含解析后生成的流程定义JSON、统计数据和引用关系。
     *
     * @author wuyongle
     * @date 2026-05-15
     */
    @Getter
    @Builder
    public static class FlowConfigMetaData {

        /** JSON格式的流程定义内容 */
        private final String definitionContent;

        /** 统计数据 */
        private final FlowStatistics flowStatistics;

        /** 引用关系列表 */
        private final List<ReferenceVisitor.ReferenceInfo> references;
    }

}
