package cn.caijiajia.textengine.chat.graph.admin.service.impl;

import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowBizException;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowErrorCode;
import cn.caijiajia.textengine.chat.graph.admin.service.FlowVersionConfigService;
import cn.caijiajia.textengine.chat.graph.admin.service.visitor.FlowDefinitionWalker;
import cn.caijiajia.textengine.chat.graph.admin.service.visitor.JsonBuildingVisitor;
import cn.caijiajia.textengine.chat.graph.admin.service.visitor.ReferenceVisitor;
import cn.caijiajia.textengine.chat.graph.admin.service.visitor.StatisticVisitor;
import cn.caijiajia.textengine.chat.graph.admin.service.visitor.ValidationException;
import cn.caijiajia.textengine.chat.graph.dao.FlowReferenceRepository;
import cn.caijiajia.textengine.chat.graph.dao.FlowStatisticRepository;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowReference;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowStatistic;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 流程版本配置服务实现。
 * <p>
 * 负责流程版本配置的解析、校验、JSON构建、统计收集和引用关系管理。
 *
 * @author wuyongle
 * @date 2026-05-13
 */
@Slf4j
@Service
public class FlowVersionConfigServiceImpl implements FlowVersionConfigService {

    @Autowired
    private FlowDefinitionWalker flowDefinitionWalker;

    @Autowired
    private FlowStatisticRepository flowStatisticRepository;

    @Autowired
    private FlowReferenceRepository flowReferenceRepository;

    @Override
    public ParseResult parseAndSaveConfig(String tenantCode, String flowCode, Integer version,
                                          String configContent, String operator) {
        // 1. 创建所有Visitor
        JsonBuildingVisitor jsonVisitor = new JsonBuildingVisitor(flowCode);
        StatisticVisitor statisticVisitor = new StatisticVisitor();
        ReferenceVisitor referenceVisitor = new ReferenceVisitor();

        // 2. Walker遍历YAML，驱动所有Visitor（校验已内置，失败会抛出ValidationException）
        try {
            flowDefinitionWalker.walk(configContent, jsonVisitor, statisticVisitor, referenceVisitor);
        } catch (ValidationException e) {
            log.warn("版本保存校验失败，flowCode={}, version={}, errors={}",
                    flowCode, version, e.getErrors());
            throw new CsFlowBizException(CsFlowErrorCode.VALIDATION_ERROR.getCode(), e.getMessage());
        }

        // 3. 获取构建结果
        String definitionContent = jsonVisitor.getDefinitionContent();
        List<Map<String, Object>> statistics = statisticVisitor.getStatistics();
        List<ReferenceVisitor.ReferenceInfo> references = referenceVisitor.getReferences();

        // 4. 删除旧的统计数据和引用数据
        clearConfigData(tenantCode, flowCode, version);

        // 5. 写入新的统计数据
        if (!statistics.isEmpty()) {
            List<FlowStatistic> flowStatistics = new ArrayList<>();
            for (Map<String, Object> stat : statistics) {
                String statType = (String) stat.get("statType");
                String statData = (String) stat.get("statData");
                FlowStatistic flowStatistic = FlowStatistic.builder()
                        .tenantCode(tenantCode)
                        .flowCode(flowCode)
                        .version(version)
                        .statType(statType)
                        .statData(statData)
                        .createdBy(operator)
                        .updatedBy(operator)
                        .createdAt(new Date())
                        .updatedAt(new Date())
                        .build();
                flowStatistics.add(flowStatistic);
            }
            flowStatisticRepository.saveAll(flowStatistics);
        }

        // 6. 写入新的引用数据
        if (!references.isEmpty()) {
            List<FlowReference> flowReferences = new ArrayList<>();
            for (ReferenceVisitor.ReferenceInfo ref : references) {
                FlowReference flowReference = FlowReference.builder()
                        .tenantCode(tenantCode)
                        .refType(ref.getRefType())
                        .targetCode(ref.getTargetCode())
                        .sourceCode(flowCode)
                        .sourceVersion(version)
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
                flowCode, version,
                referenceVisitor.getApiReferences().size(),
                referenceVisitor.getSubFlowReferences().size());

        return new ParseResult(definitionContent, statistics, references);
    }

    @Override
    public void clearConfigData(String tenantCode, String flowCode, Integer version) {
        flowStatisticRepository.deleteByFlowCodeAndVersion(flowCode, version);
        flowReferenceRepository.deleteBySourceCodeAndVersion(tenantCode, flowCode, version);
    }
}
