package cn.caijiajia.textengine.chat.graph.admin.service.assembler;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.textengine.chat.graph.admin.dto.ApiServiceConfigDTO;
import cn.caijiajia.textengine.chat.graph.admin.dto.ApiServiceFieldDTO;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.FlowStatistics;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.NodeRef;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.StructureStatistics;
import cn.caijiajia.textengine.chat.graph.admin.service.ApiServiceQueryService;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowType;
import cn.caijiajia.textengine.chat.graph.dao.FlowStatisticRepository;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowMapper;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowReferenceMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.Flow;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowStatistic;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersion;
import cn.caijiajia.textengine.common.resp.api.csflow.RelatedFlowResp;
import cn.caijiajia.textengine.common.resp.api.csflow.VersionGetResp;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 版本响应组装器。
 * <p>
 * 负责组装版本相关的复杂响应：
 * - 解析 YAML/JSON 获取 params、canvasNodes
 * - 通过 FlowStatistic 获取统计信息
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@Component
public class VersionAssembler {

    @Autowired
    private FlowMapper flowMapper;

    @Autowired
    private FlowStatisticRepository flowStatisticRepository;

    @Autowired
    private FlowReferenceMapper flowReferenceMapper;

    @Autowired
    private ApiServiceQueryService apiServiceQueryService;

    /**
     * 组装版本详情响应。
     *
     * @param version 版本实体
     * @return 版本详情响应
     */
    public VersionGetResp assemble(FlowVersion version) {
        // 查询流程信息
        Flow flow = findFlowByCode(version.getFlowCode());

        // 查询统计信息
        List<FlowStatistic> stats = flowStatisticRepository.findByFlowCodeAndVersion(
                version.getFlowCode(), version.getVersion());
        FlowStatistics flowStats = FlowStatistics.fromFlowStatistics(stats);

        // 构建 FlowInfo
        VersionGetResp.FlowInfo flowInfo = buildFlowInfo(flow, flowStats, version);

        // 构建 ParamInfo
        VersionGetResp.ParamInfo params = buildParamInfo(flowStats);

        return VersionGetResp.builder()
                .version(version.getVersion())
                .remark(version.getRemark())
                .status(version.getStatus())
                .flowInfo(flowInfo)
                .params(params)
                .canvasLayout(version.getCanvasLayout())
                .configContent(version.getConfigContent())
                .build();
    }

    /**
     * 根据流程编码查询流程。
     *
     * @param flowCode 流程编码
     * @return 流程实体
     */
    private Flow findFlowByCode(String flowCode) {
        Condition<Flow> condition = new Condition<>(Flow.class);
        condition.and().andEqual(Flow::getFlowCode, flowCode);
        return flowMapper.findOne(condition);
    }

    /**
     * 构建 FlowInfo 对象。
     *
     * @param flow       流程实体
     * @param flowStats  统计信息
     * @param version    版本实体（用于查询引用关系）
     * @return FlowInfo
     */
    private VersionGetResp.FlowInfo buildFlowInfo(Flow flow, FlowStatistics flowStats, FlowVersion version) {
        if (flow == null) {
            return null;
        }

        VersionGetResp.FlowInfo.FlowInfoBuilder builder = VersionGetResp.FlowInfo.builder()
                .flowCode(flow.getFlowCode())
                .flowName(flow.getFlowName())
                .description(flow.getDescription())
                .flowType(flow.getFlowType())
                .flowLevel(flow.getFlowLevel())
                .bizDomain(flow.getBizDomain())
                .enableStatus(flow.getEnableStatus())
                .effectiveVersion(flow.getEffectiveVersion())
                .updatedBy(flow.getUpdatedBy())
                .updatedAt(flow.getUpdatedAt());

        // 填充统计信息
        StructureStatistics structure = flowStats.getStructure();
        if (structure != null) {
            builder.nodeCount(structure.getNodeCount())
                    .edgeCount(structure.getEdgeCount())
                    .serviceCount(structure.getApiCount());
        }

        // 填充关联流程列表（子流程被哪些主流程引用）
        List<RelatedFlowResp> relatedFlows = buildRelatedFlows(flow);
        builder.relatedFlows(relatedFlows);

        return builder.build();
    }

    /**
     * 构建关联流程列表。
     * <p>
     * 当当前流程为子流程时，查询有哪些主流程引用了它。
     * 通过 SQL 关联 flow_reference 和 flow 表直接返回 RelatedFlowResp。
     *
     * @param flow 流程实体
     * @return 关联流程列表，主流程或无引用时返回 null
     */
    private List<RelatedFlowResp> buildRelatedFlows(Flow flow) {
        // 仅子流程才查询关联流程
        if (flow == null || !FlowType.SUB.getCode().equals(flow.getFlowType())) {
            return null;
        }

        // 查询引用了该子流程的主流程列表
        List<RelatedFlowResp> relatedFlows = flowReferenceMapper.selectRelatedFlowsBySubFlowCode(
                flow.getTenantCode(), flow.getFlowCode());

        return CollectionUtils.isEmpty(relatedFlows) ? null : relatedFlows;
    }

    /**
     * 构建 ParamInfo 对象。
     * <p>
     * 从 FlowStatistics 中提取参数信息，映射为响应格式。
     *
     * @param flowStats 统计信息
     * @return ParamInfo
     */
    private VersionGetResp.ParamInfo buildParamInfo(FlowStatistics flowStats) {
        if (flowStats == null) {
            return null;
        }

        // 构建随路参数列表
        List<VersionGetResp.ParamInfo.VendorParam> vendorParams = null;
        if (CollectionUtils.isNotEmpty(flowStats.getVendorParams())) {
            vendorParams = flowStats.getVendorParams().stream()
                    .map(v -> VersionGetResp.ParamInfo.VendorParam.builder()
                            .name(v.getName())
                            .desc(v.getDesc())
                            .build())
                    .collect(Collectors.toList());
        }

        // 构建会话变量列表
        List<VersionGetResp.ParamInfo.SlotParam> slotParams = null;
        if (CollectionUtils.isNotEmpty(flowStats.getSlotVars())) {
            slotParams = flowStats.getSlotVars().stream()
                    .map(s -> {
                        NodeRef src = s.getSourceNode();
                        return VersionGetResp.ParamInfo.SlotParam.builder()
                                .name(s.getName())
                                .desc(s.getDesc())
                                .sourceNodeCode(src != null ? src.getCode() : null)
                                .sourceNodeName(src != null ? src.getName() : null)
                                .sourceNodeType(src != null ? src.getType() : null)
                                .build();
                    })
                    .collect(Collectors.toList());
        }

        // 构建服务变量列表
        List<VersionGetResp.ParamInfo.SvcParam> svcParams = null;
        if (CollectionUtils.isNotEmpty(flowStats.getApiDataList())) {
            svcParams = flowStats.getApiDataList().stream()
                    .map(a -> {
                        // 转换 sourceNodes
                        List<VersionGetResp.ParamInfo.SvcParam.SvcSourceNode> sourceNodes = null;
                        if (CollectionUtils.isNotEmpty(a.getSourceNodes())) {
                            sourceNodes = a.getSourceNodes().stream()
                                    .map(src -> VersionGetResp.ParamInfo.SvcParam.SvcSourceNode.builder()
                                            .code(src.getCode())
                                            .name(src.getName())
                                            .type(src.getType())
                                            .build())
                                    .collect(Collectors.toList());
                        }

                        // 兼容旧接口：取第一个节点
                        String firstNodeCode = null;
                        String firstNodeName = null;
                        if (CollectionUtils.isNotEmpty(a.getSourceNodes())) {
                            NodeRef first = a.getSourceNodes().get(0);
                            firstNodeCode = first.getCode();
                            firstNodeName = first.getName();
                        }

                        // 从 api_service 表查询服务描述和入参出参
                        String serviceDesc = null;
                        List<VersionGetResp.ParamInfo.SvcParam.ApiParam> input = null;
                        List<VersionGetResp.ParamInfo.SvcParam.ApiParam> output = null;
                        ApiServiceConfigDTO configDTO = apiServiceQueryService.getConfigByServiceCode(a.getServiceCode());
                        if (configDTO != null) {
                            serviceDesc = configDTO.getDesc();
                            input = convertApiFields(configDTO.getInput());
                            output = convertApiFields(configDTO.getOutput());
                        }

                        return VersionGetResp.ParamInfo.SvcParam.builder()
                                .serviceCode(a.getServiceCode())
                                .serviceDesc(serviceDesc)
                                .sourceNodes(sourceNodes)
                                .sourceNodeCode(firstNodeCode)
                                .sourceNodeName(firstNodeName)
                                .input(input)
                                .output(output)
                                .build();
                    })
                    .collect(Collectors.toList());
        }

        // 构建变量引用关系列表
        List<VersionGetResp.ParamInfo.ParamReference> paramReferences = null;
        if (CollectionUtils.isNotEmpty(flowStats.getVarReferences())) {
            paramReferences = flowStats.getVarReferences().stream()
                    .map(v -> VersionGetResp.ParamInfo.ParamReference.builder()
                            .varName(v.getVarName())
                            .varType(inferVarType(v.getVarName()))
                            .readByNodes(convertNodeRefs(v.getReadByNodes()))
                            .writtenByNodes(convertNodeRefs(v.getWrittenByNodes()))
                            .build())
                    .collect(Collectors.toList());
        }

        return VersionGetResp.ParamInfo.builder()
                .vendorParams(vendorParams)
                .slotParams(slotParams)
                .svcParams(svcParams)
                .paramReferences(paramReferences)
                .build();
    }

    /**
     * 推断变量类型。
     *
     * @param varName 变量名
     * @return 变量类型
     */
    private String inferVarType(String varName) {
        if (varName == null) {
            return null;
        }
        if (varName.startsWith("vendorParam.")) {
            return "VENDOR_PARAM";
        }
        if (varName.startsWith("slot.")) {
            return "SLOT";
        }
        if (varName.startsWith("svc.")) {
            return "SVC";
        }
        return null;
    }

    /**
     * 转换 NodeRef 列表（statistics.NodeRef → resp.ParamInfo.NodeRef）。
     *
     * @param nodeRefs 统计层的 NodeRef 列表
     * @return 响应层的 NodeRef 列表
     */
    private List<VersionGetResp.ParamInfo.ParamReference.NodeRef> convertNodeRefs(
            List<NodeRef> nodeRefs) {
        if (CollectionUtils.isEmpty(nodeRefs)) {
            return new ArrayList<>();
        }
        return nodeRefs.stream()
                .map(n -> VersionGetResp.ParamInfo.ParamReference.NodeRef.builder()
                        .nodeCode(n.getCode())
                        .nodeName(n.getName())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 将 API 服务字段定义列表转换为响应格式。
     *
     * @param fields API 服务字段定义列表
     * @return 响应格式的参数列表，为空时返回 null
     */
    private List<VersionGetResp.ParamInfo.SvcParam.ApiParam> convertApiFields(
            List<ApiServiceFieldDTO> fields) {
        if (CollectionUtils.isEmpty(fields)) {
            return null;
        }
        return fields.stream()
                .map(this::convertApiField)
                .collect(Collectors.toList());
    }

    /**
     * 将单个 API 服务字段定义转换为响应格式。
     *
     * @param field API 服务字段定义
     * @return 响应格式的参数定义
     */
    private VersionGetResp.ParamInfo.SvcParam.ApiParam convertApiField(ApiServiceFieldDTO field) {
        VersionGetResp.ParamInfo.SvcParam.ApiParam.ApiParamBuilder builder =
                VersionGetResp.ParamInfo.SvcParam.ApiParam.builder()
                        .name(field.getName())
                        .type(field.getType())
                        .required(field.getRequired())
                        .desc(field.getDesc());

        // 转换 items（数组元素结构）
        if (field.getItems() != null) {
            builder.items(VersionGetResp.ParamInfo.SvcParam.ApiParam.FieldSchema.builder()
                    .type(field.getItems().getType())
                    .properties(convertFieldDefs(field.getItems().getProperties()))
                    .build());
        }

        // 转换 properties（对象字段结构）
        builder.properties(convertFieldDefs(field.getProperties()));

        return builder.build();
    }

    /**
     * 将 API 服务字段属性列表转换为响应格式的字段定义列表。
     *
     * @param properties API 服务字段属性列表
     * @return 响应格式的字段定义列表，为空时返回 null
     */
    private List<VersionGetResp.ParamInfo.SvcParam.ApiParam.FieldDef> convertFieldDefs(
            List<ApiServiceFieldDTO> properties) {
        if (CollectionUtils.isEmpty(properties)) {
            return null;
        }
        return properties.stream()
                .map(p -> VersionGetResp.ParamInfo.SvcParam.ApiParam.FieldDef.builder()
                        .name(p.getName())
                        .type(p.getType())
                        .desc(p.getDesc())
                        .build())
                .collect(Collectors.toList());
    }
}
