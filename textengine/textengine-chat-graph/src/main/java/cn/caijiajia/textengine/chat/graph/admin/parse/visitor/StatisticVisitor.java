package cn.caijiajia.textengine.chat.graph.admin.parse.visitor;

import cn.caijiajia.textengine.chat.graph.admin.parse.FlowDefinition;
import cn.caijiajia.textengine.chat.graph.admin.parse.edge.ConditionEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.edge.FlowEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.ApiDataDefinition;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.FlowStatistics;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.NodeRef;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.SlotVarDefinition;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.StructureStatistics;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.VarReference;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.VendorParamDefinition;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.CallApiNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.EscalateNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.FillSlotNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.FlowNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.ReplyNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.StartNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.SubFlowNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.TransferToHumanNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.ParamBinding;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.VariableDeclaration;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowStatisticType;
import com.alibaba.fastjson.JSON;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 统计收集访问者。
 * <p>
 * 在 Walker 遍历 YAML 时收集四种统计信息：
 * <ul>
 *   <li>STRUCTURE: 节点数、连线数、API数</li>
 *   <li>VENDOR_PARAM: 随路参数定义</li>
 *   <li>SLOT_VAR: 会话变量定义（按 name 去重）</li>
 *   <li>API_DATA: API数据定义（按 serviceCode 去重，只记录服务编码和关联节点）</li>
 *   <li>VAR_REF: 变量引用关系（生产者/消费者双向追踪）</li>
 * </ul>
 *
 * @author wuyongle
 * @date 2026-05-19
 */
public class StatisticVisitor implements FlowDefinitionVisitor {

    /** 变量引用正则：匹配 vendorParam.xxx, slot.xxx, svc.xxx.yyy 形式 */
    private static final Pattern VAR_REF_PATTERN = Pattern.compile(
            "(vendorParam\\.[a-zA-Z0-9_.]+|slot\\.[a-zA-Z0-9_.]+|svc\\.[a-zA-Z0-9_.]+)"
    );

    // ==================== STRUCTURE 统计 ====================

    /** 节点总数 */
    private int nodeCount = 0;

    /** 连线总数 */
    private int edgeCount = 0;

    /** API调用总数（去重后的服务数） */
    private int apiCount = 0;

    // ==================== VENDOR_PARAM 统计 ====================

    /** 随路参数定义列表 */
    private List<VendorParamDefinition> vendorParams = new ArrayList<>();

    // ==================== SLOT_VAR 统计（去重） ====================

    /** 会话变量定义列表 */
    private List<SlotVarDefinition> slotVars = new ArrayList<>();

    /** 会话变量名去重集合 */
    private Set<String> slotVarNames = new LinkedHashSet<>();

    // ==================== API_DATA 统计（去重） ====================

    /** API数据映射：serviceCode → ApiDataDefinition */
    private Map<String, ApiDataDefinition> apiDataMap = new LinkedHashMap<>();

    // ==================== VAR_REF 统计 ====================

    /** 变量写入节点映射：varName → Set<nodeCode> */
    private Map<String, Set<String>> varWriteNodes = new LinkedHashMap<>();

    /** 变量读取节点映射：varName → Set<nodeCode> */
    private Map<String, Set<String>> varReadNodes = new LinkedHashMap<>();

    // ==================== 当前处理状态 ====================

    /** 节点信息缓存: code → NodeInfo */
    private Map<String, NodeInfo> nodeInfoMap = new LinkedHashMap<>();

    /** 当前处理的节点 */
    private FlowNode currentNode;

    /**
     * 节点信息内部类。
     */
    private static class NodeInfo {
        String name;
        String type;

        NodeInfo(String name, String type) {
            this.name = name;
            this.type = type;
        }
    }

    @Override
    public void enterFlow(FlowDefinition definition) {
        nodeCount = 0;
        edgeCount = 0;
        apiCount = 0;
        vendorParams = new ArrayList<>();
        slotVars = new ArrayList<>();
        slotVarNames = new LinkedHashSet<>();
        apiDataMap = new LinkedHashMap<>();
        varWriteNodes = new LinkedHashMap<>();
        varReadNodes = new LinkedHashMap<>();
        nodeInfoMap = new LinkedHashMap<>();
    }

    @Override
    public void visitVendorParam(VendorParamDefinition param) {
        vendorParams.add(param);

        String varName = "vendorParam." + param.getName();
        addVarWriteRef(varName, "INPUT");
    }

    @Override
    public void enterNode(FlowNode node) {
        this.currentNode = node;

        nodeInfoMap.put(node.getCode(), new NodeInfo(node.getName(), node.getNodeType().getCode()));
        nodeCount++;
    }

    @Override
    public void visitEdge(FlowEdge edge, FlowNode sourceNode) {
        edgeCount++;

        if (edge instanceof ConditionEdge) {
            ConditionEdge conditionEdge = (ConditionEdge) edge;
            String expression = conditionEdge.getExpression();
            if (expression != null && !expression.trim().isEmpty() && !"null".equals(expression)) {
                extractVarRefs(expression, sourceNode.getCode());
            }
        }
    }

    @Override
    public void exitNode(FlowNode node) {
        this.currentNode = null;
    }

    @Override
    public void exitFlow(FlowDefinition definition) {
        // 计算去重后的 API 数
        apiCount = apiDataMap.size();
    }

    // ======================== 节点特化回调 ========================

    @Override
    public void visitStartNode(StartNode node) {
        // Start 节点：子流程入参
        List<VariableDeclaration> inputs = node.getInputs();
        if (inputs != null) {
            for (VariableDeclaration input : inputs) {
                String inputName = input.getName();
                if (inputName != null && !inputName.isEmpty()) {
                    registerSlotVar(inputName, node, input);
                }
            }
        }
    }

    @Override
    public void visitCallApiNode(CallApiNode node) {
        String service = node.getService();
        if (service == null || service.isEmpty()) {
            return;
        }

        // 记录 API 数据（按 serviceCode 去重，支持多节点调用同一 API）
        registerApiData(service, node);

        // 处理 params（支持 ref 和 collect 模式）
        List<ParamBinding> params = node.getParams();
        if (params != null) {
            for (ParamBinding param : params) {
                // 跳过 null 元素（解析失败时可能产生）
                if (param == null) {
                    continue;
                }
                String mode = param.getMode();
                if (mode == null) {
                    continue;
                }
                if ("ref".equals(mode)) {
                    extractVarRefFromFrom(param.getFrom(), node.getCode());
                } else if ("collect".equals(mode)) {
                    String key = param.getName();
                    if (key != null && !key.isEmpty()) {
                        registerSlotVar(key, node);
                    }
                }
            }
        }

        // 处理 collectPrompt 模板引用
        if (node.getCollectPrompt() != null) {
            extractVarRefs(node.getCollectPrompt(), node.getCode());
        }
    }

    @Override
    public void visitFillSlotNode(FillSlotNode node) {
        List<VariableDeclaration> slots = node.getSlots();
        if (slots != null) {
            for (VariableDeclaration slot : slots) {
                String slotName = slot.getName();
                if (slotName != null && !slotName.isEmpty()) {
                    registerSlotVar(slotName, node, slot);
                }
            }
        }

        // 处理 collectPrompt 模板引用
        if (node.getCollectPrompt() != null) {
            extractVarRefs(node.getCollectPrompt(), node.getCode());
        }
    }

    @Override
    public void visitSubFlowNode(SubFlowNode node) {
        // 处理输入映射引用（消费者）
        List<ParamBinding> inputsMapping = node.getInputsMapping();
        if (inputsMapping != null) {
            for (ParamBinding mapping : inputsMapping) {
                // 跳过 null 元素（解析失败时可能产生）
                if (mapping == null) {
                    continue;
                }
                if ("ref".equals(mapping.getMode())) {
                    extractVarRefFromFrom(mapping.getFrom(), node.getCode());
                }
            }
        }

        // 处理输出槽位（生产者：子流程输出变量）
        List<VariableDeclaration> outputSlots = node.getOutputSlots();
        if (outputSlots != null) {
            for (VariableDeclaration slot : outputSlots) {
                String slotName = slot.getName();
                if (slotName != null && !slotName.isEmpty()) {
                    registerSlotVar(slotName, node, slot);
                }
            }
        }
    }

    @Override
    public void visitReplyNode(ReplyNode node) {
        // 提取 prompt、reply 中的模板引用
        if (node.getPrompt() != null) {
            extractVarRefs(node.getPrompt(), node.getCode());
        }
        if (node.getReply() != null) {
            extractVarRefs(node.getReply(), node.getCode());
        }
    }

    @Override
    public void visitTransferToHumanNode(TransferToHumanNode node) {
        // 追踪 params 中 from 字段的变量引用
        if (node.getParams() != null) {
            for (var param : node.getParams()) {
                extractVarRefFromFrom(param.getFrom(), node.getCode());
            }
        }
    }

    @Override
    public void visitEscalateNode(EscalateNode node) {
        // 追踪 params 中 from 字段的变量引用
        if (node.getParams() != null) {
            for (var param : node.getParams()) {
                if (param != null) {
                    extractVarRefFromFrom(param.getFrom(), node.getCode());
                }
            }
        }
    }

    // ==================== 辅助方法 ====================

    /**
     * 从 from 字段中提取变量引用。
     *
     * @param from     from 字段值
     * @param nodeCode 节点编码
     */
    private void extractVarRefFromFrom(String from, String nodeCode) {
        if (from == null || from.trim().isEmpty()) {
            return;
        }
        addVarReadRef(from.trim(), nodeCode);
    }

    /**
     * 从文本中提取变量引用（正则匹配）。
     *
     * @param text     包含模板的文本
     * @param nodeCode 节点编码
     */
    private void extractVarRefs(String text, String nodeCode) {
        if (text == null || text.isEmpty()) {
            return;
        }

        Matcher matcher = VAR_REF_PATTERN.matcher(text);
        while (matcher.find()) {
            addVarReadRef(matcher.group(1), nodeCode);
        }
    }

    /**
     * 添加变量写入引用。
     *
     * @param varName  变量名
     * @param nodeCode 节点编码
     */
    private void addVarWriteRef(String varName, String nodeCode) {
        varWriteNodes.computeIfAbsent(varName, k -> new LinkedHashSet<>()).add(nodeCode);
    }

    /**
     * 添加变量读取引用。
     *
     * @param varName  变量名
     * @param nodeCode 节点编码
     */
    private void addVarReadRef(String varName, String nodeCode) {
        varReadNodes.computeIfAbsent(varName, k -> new LinkedHashSet<>()).add(nodeCode);
    }

    /**
     * 注册 API 数据（按 serviceCode 去重）。
     *
     * @param service 服务编码
     * @param node    调用节点
     */
    private void registerApiData(String service, FlowNode node) {
        NodeRef nodeRef = buildNodeRef(node);

        ApiDataDefinition existing = apiDataMap.get(service);
        if (existing == null) {
            ApiDataDefinition apiData = ApiDataDefinition.builder()
                    .serviceCode(service)
                    .sourceNodes(new ArrayList<>())
                    .build();
            apiData.addSourceNode(nodeRef);
            apiDataMap.put(service, apiData);
        } else {
            // 同一服务多次调用，追加节点
            existing.addSourceNode(nodeRef);
        }

        // 记录变量写入关系（所有调用节点都记录）
        String outputVarName = "svc." + service + ".output";
        addVarWriteRef(outputVarName, node.getCode());
    }

    /**
     * 注册会话变量（按 name 去重）。
     *
     * @param slotName slot 名称
     * @param node     节点
     */
    private void registerSlotVar(String slotName, FlowNode node) {
        registerSlotVar(slotName, node, null);
    }

    /**
     * 注册会话变量（按 name 去重，带属性）。
     * <p>
     * 首次出现的变量会被记录，后续同名变量忽略。
     *
     * @param slotName slot 名称
     * @param node     节点
     * @param slot     slot 属性（可选）
     */
    private void registerSlotVar(String slotName, FlowNode node, VariableDeclaration slot) {
        String varName = "slot." + slotName;

        // 去重：首次出现的变量才记录
        if (!slotVarNames.add(varName)) {
            // 变量已存在，只补充写入关系
            addVarWriteRef(varName, node.getCode());
            return;
        }

        String type = slot != null ? slot.getType() : null;
        String desc = slot != null ? slot.getDesc() : null;

        SlotVarDefinition slotVar = SlotVarDefinition.builder()
                .name(varName)
                .type(type != null ? type : "string")
                .sourceNode(buildNodeRef(node))
                .desc(desc != null ? desc : "")
                .build();
        slotVars.add(slotVar);

        addVarWriteRef(varName, node.getCode());
    }

    /**
     * 构建节点引用。
     *
     * @param node 节点
     * @return NodeRef 对象
     */
    private NodeRef buildNodeRef(FlowNode node) {
        return NodeRef.builder()
                .code(node.getCode())
                .name(node.getName())
                .type(node.getNodeType().getCode())
                .build();
    }

    /**
     * 构建节点引用（根据编码）。
     *
     * @param nodeCode 节点编码
     * @return NodeRef 对象
     */
    private NodeRef buildNodeRef(String nodeCode) {
        if (nodeCode == null) {
            return null;
        }
        // 特殊处理 INPUT（随路参数）
        if ("INPUT".equals(nodeCode)) {
            return NodeRef.builder()
                    .code("INPUT")
                    .name("输入参数")
                    .type("INPUT")
                    .build();
        }
        NodeInfo info = nodeInfoMap.get(nodeCode);
        return NodeRef.builder()
                .code(nodeCode)
                .name(info != null ? info.name : null)
                .type(info != null ? info.type : null)
                .build();
    }

    // ==================== 结果获取方法 ====================

    /**
     * 获取所有统计结果（类型化聚合对象）。
     *
     * @return 统计聚合对象
     */
    public FlowStatistics getFlowStatistics() {
        return FlowStatistics.builder()
                .structure(StructureStatistics.builder()
                        .nodeCount(nodeCount)
                        .edgeCount(edgeCount)
                        .apiCount(apiCount)
                        .build())
                .vendorParams(new ArrayList<>(vendorParams))
                .slotVars(new ArrayList<>(slotVars))
                .apiDataList(new ArrayList<>(apiDataMap.values()))
                .varReferences(buildVarReferences())
                .build();
    }

    /**
     * 获取所有统计结果（兼容旧接口）。
     *
     * @return 统计结果列表
     */
    public List<Map<String, Object>> getStatistics() {
        List<Map<String, Object>> result = new ArrayList<>();

        result.add(createStatistic(FlowStatisticType.STRUCTURE.getCode(), buildStructureStatistics()));
        result.add(createStatistic(FlowStatisticType.VENDOR_PARAM.getCode(), JSON.toJSONString(vendorParams)));
        result.add(createStatistic(FlowStatisticType.SLOT_VAR.getCode(), JSON.toJSONString(slotVars)));
        result.add(createStatistic(FlowStatisticType.API_DATA.getCode(), JSON.toJSONString(new ArrayList<>(apiDataMap.values()))));
        result.add(createStatistic(FlowStatisticType.VAR_REF.getCode(), buildVarRefData()));

        return result;
    }

    private Map<String, Object> createStatistic(String statType, Object statData) {
        Map<String, Object> stat = new LinkedHashMap<>();
        stat.put("statType", statType);
        stat.put("statData", JSON.toJSONString(statData));
        return stat;
    }

    private StructureStatistics buildStructureStatistics() {
        return StructureStatistics.builder()
                .nodeCount(nodeCount)
                .edgeCount(edgeCount)
                .apiCount(apiCount)
                .build();
    }

    /**
     * 构建变量引用关系列表。
     *
     * @return 变量引用关系列表
     */
    private List<VarReference> buildVarReferences() {
        List<VarReference> result = new ArrayList<>();

        Set<String> allVars = new LinkedHashSet<>();
        allVars.addAll(varWriteNodes.keySet());
        allVars.addAll(varReadNodes.keySet());

        for (String varName : allVars) {
            Set<String> writers = varWriteNodes.get(varName);
            Set<String> readers = varReadNodes.get(varName);

            VarReference varRef = VarReference.builder()
                    .varName(varName)
                    .writtenByNodes(buildNodeRefList(writers))
                    .readByNodes(buildNodeRefList(readers))
                    .build();
            result.add(varRef);
        }

        return result;
    }

    /**
     * 从节点编码集合构建 NodeRef 列表。
     *
     * @param nodeCodes 节点编码集合
     * @return NodeRef 列表
     */
    private List<NodeRef> buildNodeRefList(Set<String> nodeCodes) {
        if (nodeCodes == null || nodeCodes.isEmpty()) {
            return Collections.emptyList();
        }
        List<NodeRef> result = new ArrayList<>();
        for (String nodeCode : nodeCodes) {
            NodeRef nodeRef = buildNodeRef(nodeCode);
            if (nodeRef != null) {
                result.add(nodeRef);
            }
        }
        return result;
    }

    /**
     * 构建变量引用数据（兼容旧格式）。
     *
     * @return 变量引用数据列表
     */
    private List<Map<String, Object>> buildVarRefData() {
        List<Map<String, Object>> result = new ArrayList<>();

        Set<String> allVars = new LinkedHashSet<>();
        allVars.addAll(varWriteNodes.keySet());
        allVars.addAll(varReadNodes.keySet());

        for (String varName : allVars) {
            Map<String, Object> varRef = new LinkedHashMap<>();
            varRef.put("varName", varName);
            varRef.put("writeNodes", new ArrayList<>(varWriteNodes.getOrDefault(varName, Collections.emptySet())));
            varRef.put("readNodes", new ArrayList<>(varReadNodes.getOrDefault(varName, Collections.emptySet())));

            result.add(varRef);
        }

        return result;
    }
}
