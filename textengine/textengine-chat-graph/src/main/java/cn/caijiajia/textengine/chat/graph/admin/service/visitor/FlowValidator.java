package cn.caijiajia.textengine.chat.graph.admin.service.visitor;

import cn.caijiajia.textengine.chat.graph.config.dto.ValidationError;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 流程校验器。
 * <p>
 * 内置于 Walker 中执行校验，校验失败时中断遍历。
 * 使用策略模式按节点类型分派校验逻辑。
 * <p>
 * 错误信息格式：{@code [节点code/节点name] 具体错误描述}
 * <p>
 * 校验规则：
 * <ul>
 *   <li>全局：有且仅有一个start节点、节点code唯一、边目标存在、无孤立节点</li>
 *   <li>节点属性：按类型校验必填字段、字段值有效性</li>
 *   <li>边规则：按节点类型校验边类型、边数量</li>
 * </ul>
 *
 * @author wuyongle
 * @date 2026-05-13
 */
class FlowValidator {

    // ======================== 错误编码常量 ========================

    static final String DUPLICATE_NODE_CODE = "DUPLICATE_NODE_CODE";
    static final String DUPLICATE_VENDOR_PARAM = "DUPLICATE_VENDOR_PARAM";
    static final String MISSING_START_NODE = "MISSING_START_NODE";
    static final String MULTIPLE_START_NODES = "MULTIPLE_START_NODES";
    static final String EDGE_TARGET_NOT_FOUND = "EDGE_TARGET_NOT_FOUND";
    static final String ORPHAN_NODE = "ORPHAN_NODE";
    static final String MISSING_FIELD = "MISSING_FIELD";
    static final String INVALID_FIELD = "INVALID_FIELD";
    static final String DUPLICATE_FIELD = "DUPLICATE_FIELD";
    static final String INVALID_EDGE_TYPE = "INVALID_EDGE_TYPE";
    static final String EDGE_NOT_ALLOWED = "EDGE_NOT_ALLOWED";
    static final String MISSING_EDGE = "MISSING_EDGE";
    static final String MULTIPLE_DEFAULT_BRANCH = "MULTIPLE_DEFAULT_BRANCH";
    static final String NODES_EMPTY = "NODES_EMPTY";

    // ======================== 状态追踪 ========================

    /** 校验错误列表 */
    private final List<ValidationError> errors = new ArrayList<>();

    /** 节点编码与索引映射 */
    private final LinkedHashMap<String, Integer> nodeCodeIndexMap = new LinkedHashMap<>();

    /** 随路变量名称集合 */
    private final Set<String> vendorParamNames = new LinkedHashSet<>();

    /** start节点计数 */
    private int startNodeCount = 0;

    /** start节点编码 */
    private String startNodeCode = null;

    /** 边目标节点集合 */
    private final Set<String> edgeTargets = new LinkedHashSet<>();

    /** 当前节点状态 */
    private CurrentNodeState currentNode = null;

    /** 节点序号 */
    private int nodeIndex = 0;

    /** 随路变量序号 */
    private int vendorParamIndex = 0;

    /** 节点属性校验器映射 */
    private final Map<String, NodePropsValidator> propsValidators = new LinkedHashMap<>();

    /** 节点边校验器映射 */
    private final Map<String, NodeEdgesValidator> edgesValidators = new LinkedHashMap<>();

    // ======================== 构造函数 ========================

    /**
     * 构造函数，注册所有节点校验器。
     */
    FlowValidator() {
        registerValidators();
    }

    /**
     * 注册节点校验器。
     */
    private void registerValidators() {
        // 属性校验器
        registerPropsValidator("start", this::validateStartNodeProps);
        registerPropsValidator("reply", this::validateReplyNodeProps);
        registerPropsValidator("callApi", this::validateCallApiNodeProps);
        registerPropsValidator("fillSlot", this::validateFillSlotNodeProps);
        registerPropsValidator("subFlow", this::validateSubFlowNodeProps);
        registerPropsValidator("return", this::validateReturnNodeProps);
        registerPropsValidator("escalate", this::validateEscalateNodeProps);

        // 边校验器
        registerEdgesValidator("start", this::validateStartNodeEdges);
        registerEdgesValidator("judgement", this::validateJudgementNodeEdges);
        registerEdgesValidator("reply", this::validateReplyNodeEdges);
        registerEdgesValidator("callApi", this::validateCallApiNodeEdges);
        registerEdgesValidator("fillSlot", this::validateFillSlotNodeEdges);
        registerEdgesValidator("subFlow", this::validateSubFlowNodeEdges);
        registerEdgesValidator("return", (path, edgeInfos) -> validateNoEdgeAllowed(path, "return", edgeInfos));
        registerEdgesValidator("transferToHuman", (path, edgeInfos) -> validateNoEdgeAllowed(path, "transferToHuman", edgeInfos));
        registerEdgesValidator("escalate", (path, edgeInfos) -> validateNoEdgeAllowed(path, "escalate", edgeInfos));
    }

    // ======================== 生命周期方法 ========================

    /**
     * 重置状态，开始新一轮校验。
     */
    void reset() {
        errors.clear();
        nodeCodeIndexMap.clear();
        vendorParamNames.clear();
        startNodeCount = 0;
        startNodeCode = null;
        edgeTargets.clear();
        currentNode = null;
        nodeIndex = 0;
        vendorParamIndex = 0;
    }

    /**
     * 流程开始（与Visitor.enterFlow对应）。
     * <p>
     * 当前实现中reset已包含初始化逻辑，此方法为空实现，
     * 保留是为了与Visitor接口保持一致的调用模式。
     */
    void enterFlow() {
        // reset() 已完成初始化
    }

    /**
     * 校验随路变量。
     *
     * @param name 变量名称
     * @param desc 变量描述
     * @param type 变量类型
     */
    void validateVendorParam(String name, String desc, String type) {
        String path = "vendorParams[" + vendorParamIndex + "].name";
        String typePath = "vendorParams[" + (vendorParamIndex - 1 < 0 ? 0 : vendorParamIndex - 1) + "].type";

        if (name == null || name.trim().isEmpty()) {
            addError(path, MISSING_FIELD, "随路变量名称不能为空");
            vendorParamIndex++;
            return;
        }
        if (!vendorParamNames.add(name)) {
            addError(path, DUPLICATE_VENDOR_PARAM, "随路变量名称 '" + name + "' 重复");
        }

        // 校验 type 是否合法
        if (type != null && !type.trim().isEmpty()) {
            String typeStr = type.trim();
            if (!"string".equals(typeStr) && !"number".equals(typeStr)
                    && !"boolean".equals(typeStr) && !"object".equals(typeStr)
                    && !"array".equals(typeStr)) {
                addError(typePath, INVALID_FIELD,
                        "随路变量 '" + name + "' 的类型必须为 string/number/boolean/object/array，当前为 '" + typeStr + "'");
            }
        }
        vendorParamIndex++;
    }

    /**
     * 进入节点校验。
     *
     * @param nodeType 节点类型
     * @param code     节点编码
     * @param name     节点名称
     * @param props    节点属性
     */
    void enterNode(String nodeType, String code, String name, Map<String, Object> props) {
        // 初始化当前节点状态
        currentNode = new CurrentNodeState();
        currentNode.nodeType = nodeType;
        currentNode.code = code;
        currentNode.name = name;
        currentNode.props = props != null ? props : Collections.emptyMap();
        currentNode.edgeInfos = new ArrayList<>();
        currentNode.nodePath = "nodes[" + nodeIndex + "]";

        // 节点编码唯一性检查
        if (code != null && !code.trim().isEmpty()) {
            if (nodeCodeIndexMap.containsKey(code)) {
                addError(currentNode.nodePath + ".code", DUPLICATE_NODE_CODE,
                        nodeLabel(code, name) + "的节点编码 '" + code + "' 重复");
            } else {
                nodeCodeIndexMap.put(code, nodeIndex);
            }
        } else {
            addError(currentNode.nodePath + ".code", MISSING_FIELD, "节点编码不能为空");
        }

        // 节点名称必填检查
        if (name == null || name.trim().isEmpty()) {
            addError(currentNode.nodePath + ".name", MISSING_FIELD,
                    nodeLabel(code, name) + "的name不能为空");
        }

        // start节点计数
        if ("start".equals(nodeType)) {
            startNodeCount++;
            startNodeCode = code;
        }

        // 分派属性校验
        NodePropsValidator propsValidator = propsValidators.get(nodeType);
        if (propsValidator != null) {
            propsValidator.validate(currentNode.nodePath, currentNode.props);
        }

        nodeIndex++;
    }

    /**
     * 访问边校验。
     *
     * @param edgeType 边类型
     * @param nodeCode 来源节点编码
     * @param props    边属性
     */
    void visitEdge(String edgeType, String nodeCode, Map<String, Object> props) {
        if (currentNode == null) {
            return;
        }

        // 收集边信息
        currentNode.edgeInfos.add(new EdgeInfo(edgeType, props != null ? props : Collections.emptyMap()));

        // 收集边目标
        if (props != null) {
            Object to = props.get("to");
            if (to != null) {
                edgeTargets.add(to.toString());
            }
        }

        // userSay 边的 label 必填
        if ("userSay".equals(edgeType)) {
            if (props == null) {
                addError(currentNode.nodePath + ".edges[" + (currentNode.edgeInfos.size() - 1) + "].label",
                        MISSING_FIELD, nodeLabel() + "的userSay边label不能为空");
            } else {
                Object label = props.get("label");
                if (label == null || label.toString().trim().isEmpty()) {
                    addError(currentNode.nodePath + ".edges[" + (currentNode.edgeInfos.size() - 1) + "].label",
                            MISSING_FIELD, nodeLabel() + "的userSay边label不能为空");
                }
            }
        }
    }

    /**
     * 离开节点校验。
     *
     * @param nodeType 节点类型
     * @param code     节点编码
     */
    void exitNode(String nodeType, String code) {
        if (currentNode == null) {
            return;
        }

        // 分派边校验
        NodeEdgesValidator edgesValidator = edgesValidators.get(nodeType);
        if (edgesValidator != null) {
            edgesValidator.validate(currentNode.nodePath, currentNode.edgeInfos);
        }

        currentNode = null;
    }

    /**
     * 流程结束校验（全局校验）。
     */
    void exitFlow() {
        // nodes 必须非空
        if (nodeCodeIndexMap.isEmpty()) {
            addError("nodes", NODES_EMPTY, "流程节点列表不能为空");
            return; // 节点为空时，后续校验无意义
        }

        // 有且仅有一个start节点
        if (startNodeCount == 0) {
            addError("nodes", MISSING_START_NODE, "流程必须有且仅有一个start节点");
        } else if (startNodeCount > 1) {
            addError("nodes", MULTIPLE_START_NODES, "流程只能有一个start节点，当前有" + startNodeCount + "个");
        }

        // 所有边目标节点存在
        for (String target : edgeTargets) {
            if (!nodeCodeIndexMap.containsKey(target)) {
                addError("edges", EDGE_TARGET_NOT_FOUND, "边目标节点 '" + target + "' 不存在");
            }
        }

        // 无孤立节点
        for (Map.Entry<String, Integer> entry : nodeCodeIndexMap.entrySet()) {
            String nodeCode = entry.getKey();
            Integer idx = entry.getValue();
            if (!nodeCode.equals(startNodeCode) && !edgeTargets.contains(nodeCode)) {
                addError("nodes[" + idx + "]", ORPHAN_NODE, "节点 '" + nodeCode + "' 无入边，为孤立节点");
            }
        }
    }

    // ======================== 结果获取 ========================

    /**
     * 获取校验错误列表。
     *
     * @return 错误列表
     */
    List<ValidationError> getErrors() {
        return Collections.unmodifiableList(errors);
    }

    /**
     * 判断校验是否通过。
     *
     * @return true-通过，false-不通过
     */
    boolean isValid() {
        return errors.isEmpty();
    }

    // ======================== 校验器注册 ========================

    private void registerPropsValidator(String nodeType, NodePropsValidator validator) {
        propsValidators.put(nodeType, validator);
    }

    private void registerEdgesValidator(String nodeType, NodeEdgesValidator validator) {
        edgesValidators.put(nodeType, validator);
    }

    // ======================== 节点属性校验器 ========================

    private void validateStartNodeProps(String path, Map<String, Object> props) {
        Object inputsObj = props.get("inputs");
        if (inputsObj instanceof List) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> inputs = (List<Map<String, Object>>) inputsObj;
            Set<String> names = new HashSet<>();
            for (int i = 0; i < inputs.size(); i++) {
                Map<String, Object> input = inputs.get(i);
                if (input == null) continue;
                Object nameObj = input.get("name");
                String inputName = nameObj != null ? nameObj.toString() : null;
                if (inputName != null && !names.add(inputName)) {
                    addError(path + ".inputs[" + i + "].name", DUPLICATE_FIELD,
                            nodeLabel() + "的inputs中名称 '" + inputName + "' 重复");
                }
            }
        }
    }

    private void validateReplyNodeProps(String path, Map<String, Object> props) {
        Object type = props.get("type");
        if (type == null || type.toString().trim().isEmpty()) {
            addError(path + ".type", MISSING_FIELD, nodeLabel() + "的type不能为空");
            return;
        }

        String typeStr = type.toString();
        if (!"llm".equals(typeStr) && !"config".equals(typeStr)) {
            addError(path + ".type", INVALID_FIELD, nodeLabel() + "的type必须为'llm'或'config'，当前为'" + typeStr + "'");
            return;
        }

        if ("llm".equals(typeStr)) {
            Object prompt = props.get("prompt");
            if (prompt == null || prompt.toString().trim().isEmpty()) {
                addError(path + ".prompt", MISSING_FIELD, nodeLabel() + "的type为'llm'时prompt必填");
            }
        }
        if ("config".equals(typeStr)) {
            Object reply = props.get("reply");
            if (reply == null || reply.toString().trim().isEmpty()) {
                addError(path + ".reply", MISSING_FIELD, nodeLabel() + "的type为'config'时reply必填");
            }
        }
        validateMaxStayCount(path, props);
    }

    private void validateCallApiNodeProps(String path, Map<String, Object> props) {
        Object service = props.get("service");
        if (service == null || service.toString().trim().isEmpty()) {
            addError(path + ".service", MISSING_FIELD, nodeLabel() + "的service不能为空");
        }

        // exceptionHandling 校验
        Object exceptionHandling = props.get("exceptionHandling");
        if (exceptionHandling != null) {
            String handling = exceptionHandling.toString();
            if (!"transferToHuman".equals(handling) && !"exitFlow".equals(handling)) {
                addError(path + ".exceptionHandling", INVALID_FIELD,
                        nodeLabel() + "的exceptionHandling必须为'transferToHuman'或'exitFlow'，当前为'" + handling + "'");
            }
        }

        // exceptionReply 必填
        Object exceptionReply = props.get("exceptionReply");
        if (exceptionReply == null || exceptionReply.toString().trim().isEmpty()) {
            addError(path + ".exceptionReply", MISSING_FIELD, nodeLabel() + "的exceptionReply不能为空");
        }

        Object paramsObj = props.get("params");
        if (paramsObj instanceof List) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> params = (List<Map<String, Object>>) paramsObj;
            boolean hasCollectParam = false;
            Set<String> paramNames = new HashSet<>();

            for (int i = 0; i < params.size(); i++) {
                Map<String, Object> param = params.get(i);
                if (param == null) continue;

                // params.name 唯一性校验
                Object nameObj = param.get("name");
                String paramName = nameObj != null ? nameObj.toString() : null;
                if (paramName != null && !paramNames.add(paramName)) {
                    addError(path + ".params[" + i + "].name", DUPLICATE_FIELD,
                            nodeLabel() + "的params中名称 '" + paramName + "' 重复");
                }

                String mode = param.get("mode") != null ? param.get("mode").toString() : null;

                if ("ref".equals(mode)) {
                    Object from = param.get("from");
                    if (from == null) {
                        addError(path + ".params[" + i + "].from", MISSING_FIELD,
                                nodeLabel() + "的参数mode为'ref'时from必填");
                    }
                } else if ("literal".equals(mode)) {
                    Object value = param.get("value");
                    if (value == null || value.toString().trim().isEmpty()) {
                        addError(path + ".params[" + i + "].value", MISSING_FIELD,
                                nodeLabel() + "的参数mode为'literal'时value必填");
                    }
                } else if ("collect".equals(mode)) {
                    hasCollectParam = true;
                    // mode=collect 时禁止 from
                    Object from = param.get("from");
                    if (from != null) {
                        addError(path + ".params[" + i + "].from", INVALID_FIELD,
                                nodeLabel() + "的参数mode为'collect'时不得配置from");
                    }
                }
            }

            if (hasCollectParam) {
                Object collectPrompt = props.get("collectPrompt");
                if (collectPrompt == null || collectPrompt.toString().trim().isEmpty()) {
                    addError(path + ".collectPrompt", MISSING_FIELD,
                            nodeLabel() + "存在collect参数时collectPrompt必填");
                }
                validateMaxStayCount(path, props);
            }
        }
    }

    private void validateFillSlotNodeProps(String path, Map<String, Object> props) {
        Object slotsObj = props.get("slots");
        if (slotsObj == null) {
            addError(path + ".slots", MISSING_FIELD, nodeLabel() + "的slots不能为空");
        } else if (slotsObj instanceof List) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> slots = (List<Map<String, Object>>) slotsObj;
            if (slots.isEmpty()) {
                addError(path + ".slots", MISSING_FIELD, nodeLabel() + "的slots不能为空");
            } else {
                Set<String> slotNames = new HashSet<>();
                for (int i = 0; i < slots.size(); i++) {
                    Map<String, Object> slot = slots.get(i);
                    if (slot == null) continue;
                    Object nameObj = slot.get("name");
                    String slotName = nameObj != null ? nameObj.toString() : null;
                    if (slotName != null && !slotNames.add(slotName)) {
                        addError(path + ".slots[" + i + "].name", DUPLICATE_FIELD,
                                nodeLabel() + "的slots中名称 '" + slotName + "' 重复");
                    }
                    // slots.desc 必填
                    Object descObj = slot.get("desc");
                    if (descObj == null || descObj.toString().trim().isEmpty()) {
                        addError(path + ".slots[" + i + "].desc", MISSING_FIELD,
                                nodeLabel() + "的slots中desc不能为空");
                    }
                }
            }
        }

        Object collectPrompt = props.get("collectPrompt");
        if (collectPrompt == null || collectPrompt.toString().trim().isEmpty()) {
            addError(path + ".collectPrompt", MISSING_FIELD, nodeLabel() + "的collectPrompt不能为空");
        }
        validateMaxStayCount(path, props);
    }

    private void validateSubFlowNodeProps(String path, Map<String, Object> props) {
        Object subFlowCode = props.get("subFlowCode");
        if (subFlowCode == null || subFlowCode.toString().trim().isEmpty()) {
            addError(path + ".subFlowCode", MISSING_FIELD, nodeLabel() + "的subFlowCode不能为空");
        }

        Object inputsMappingObj = props.get("inputsMapping");
        if (inputsMappingObj instanceof List) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> inputsMapping = (List<Map<String, Object>>) inputsMappingObj;
            Set<String> mappingNames = new HashSet<>();
            for (int i = 0; i < inputsMapping.size(); i++) {
                Map<String, Object> mapping = inputsMapping.get(i);
                if (mapping == null) continue;

                // inputsMapping.name 唯一性校验
                Object nameObj = mapping.get("name");
                String mappingName = nameObj != null ? nameObj.toString() : null;
                if (mappingName != null && !mappingNames.add(mappingName)) {
                    addError(path + ".inputsMapping[" + i + "].name", DUPLICATE_FIELD,
                            nodeLabel() + "的inputsMapping中名称 '" + mappingName + "' 重复");
                }

                String mode = mapping.get("mode") != null ? mapping.get("mode").toString() : null;

                if ("ref".equals(mode)) {
                    Object from = mapping.get("from");
                    if (from == null) {
                        addError(path + ".inputsMapping[" + i + "].from", MISSING_FIELD,
                                nodeLabel() + "的映射mode为'ref'时from必填");
                    }
                } else if ("literal".equals(mode)) {
                    Object value = mapping.get("value");
                    if (value == null || value.toString().trim().isEmpty()) {
                        addError(path + ".inputsMapping[" + i + "].value", MISSING_FIELD,
                                nodeLabel() + "的映射mode为'literal'时value必填");
                    }
                }
            }
        }
    }

    private void validateReturnNodeProps(String path, Map<String, Object> props) {
        Object outputsObj = props.get("outputs");
        if (outputsObj instanceof List) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> outputs = (List<Map<String, Object>>) outputsObj;
            Set<String> outputNames = new HashSet<>();
            for (int i = 0; i < outputs.size(); i++) {
                Map<String, Object> output = outputs.get(i);
                if (output == null) continue;
                Object nameObj = output.get("name");
                String outputName = nameObj != null ? nameObj.toString() : null;
                if (outputName != null && !outputNames.add(outputName)) {
                    addError(path + ".outputs[" + i + "].name", DUPLICATE_FIELD,
                            nodeLabel() + "的outputs中名称 '" + outputName + "' 重复");
                }
                Object from = output.get("from");
                if (from == null) {
                    addError(path + ".outputs[" + i + "].from", MISSING_FIELD,
                            nodeLabel() + "的outputs中from必填");
                }
            }
        }
    }

    private void validateEscalateNodeProps(String path, Map<String, Object> props) {
        Object targetFlow = props.get("targetFlow");
        if (targetFlow == null || targetFlow.toString().trim().isEmpty()) {
            addError(path + ".targetFlow", MISSING_FIELD, nodeLabel() + "的targetFlow不能为空");
        }
    }

    // ======================== 节点边校验器 ========================

    private void validateStartNodeEdges(String path, List<EdgeInfo> edgeInfos) {
        long directCount = edgeInfos.stream().filter(e -> "direct".equals(e.edgeType)).count();
        if (directCount == 0) {
            addError(path + ".edges", MISSING_EDGE, nodeLabel() + "缺少必需的direct边");
        } else if (directCount > 1) {
            addError(path + ".edges", INVALID_FIELD, nodeLabel() + "的direct边超过一条，当前有" + directCount + "条");
        }

        for (int i = 0; i < edgeInfos.size(); i++) {
            if (!"direct".equals(edgeInfos.get(i).edgeType)) {
                addError(path + ".edges[" + i + "]", INVALID_EDGE_TYPE,
                        nodeLabel() + "的边必须为direct类型，当前为'" + edgeInfos.get(i).edgeType + "'");
            }
        }
    }

    private void validateJudgementNodeEdges(String path, List<EdgeInfo> edgeInfos) {
        List<EdgeInfo> conditionEdges = new ArrayList<>();
        for (EdgeInfo ei : edgeInfos) {
            if ("condition".equals(ei.edgeType)) {
                conditionEdges.add(ei);
            }
        }

        if (conditionEdges.isEmpty()) {
            addError(path + ".edges", MISSING_EDGE, nodeLabel() + "缺少必需的condition边");
        }

        long defaultCount = conditionEdges.stream().filter(e -> isDefaultBranch(e.props)).count();
        if (defaultCount > 1) {
            addError(path + ".edges", MULTIPLE_DEFAULT_BRANCH,
                    nodeLabel() + "的默认分支（expression为空）最多一条，当前有" + defaultCount + "条");
        }
    }

    private void validateReplyNodeEdges(String path, List<EdgeInfo> edgeInfos) {
        for (int i = 0; i < edgeInfos.size(); i++) {
            if (!"userSay".equals(edgeInfos.get(i).edgeType)) {
                addError(path + ".edges[" + i + "]", INVALID_EDGE_TYPE,
                        nodeLabel() + "的边必须为userSay类型，当前为'" + edgeInfos.get(i).edgeType + "'");
            }
        }
    }

    private void validateCallApiNodeEdges(String path, List<EdgeInfo> edgeInfos) {
        List<EdgeInfo> conditionEdges = new ArrayList<>();
        for (int i = 0; i < edgeInfos.size(); i++) {
            if (!"condition".equals(edgeInfos.get(i).edgeType)) {
                addError(path + ".edges[" + i + "]", INVALID_EDGE_TYPE,
                        nodeLabel() + "的边必须为condition类型，当前为'" + edgeInfos.get(i).edgeType + "'");
            } else {
                conditionEdges.add(edgeInfos.get(i));
            }
        }
        // 默认分支最多一条
        long defaultCount = conditionEdges.stream().filter(e -> isDefaultBranch(e.props)).count();
        if (defaultCount > 1) {
            addError(path + ".edges", MULTIPLE_DEFAULT_BRANCH,
                    nodeLabel() + "的默认分支最多一条，当前有" + defaultCount + "条");
        }
    }

    private void validateFillSlotNodeEdges(String path, List<EdgeInfo> edgeInfos) {
        List<EdgeInfo> conditionEdges = new ArrayList<>();
        for (int i = 0; i < edgeInfos.size(); i++) {
            if (!"condition".equals(edgeInfos.get(i).edgeType)) {
                addError(path + ".edges[" + i + "]", INVALID_EDGE_TYPE,
                        nodeLabel() + "的边必须为condition类型，当前为'" + edgeInfos.get(i).edgeType + "'");
            } else {
                conditionEdges.add(edgeInfos.get(i));
            }
        }
        // 默认分支最多一条
        long defaultCount = conditionEdges.stream().filter(e -> isDefaultBranch(e.props)).count();
        if (defaultCount > 1) {
            addError(path + ".edges", MULTIPLE_DEFAULT_BRANCH,
                    nodeLabel() + "的默认分支最多一条，当前有" + defaultCount + "条");
        }
    }

    private void validateSubFlowNodeEdges(String path, List<EdgeInfo> edgeInfos) {
        for (int i = 0; i < edgeInfos.size(); i++) {
            if (!"condition".equals(edgeInfos.get(i).edgeType)) {
                addError(path + ".edges[" + i + "]", INVALID_EDGE_TYPE,
                        nodeLabel() + "的边必须为condition类型，当前为'" + edgeInfos.get(i).edgeType + "'");
            }
        }
    }

    private void validateNoEdgeAllowed(String path, String nodeType, List<EdgeInfo> edgeInfos) {
        if (!edgeInfos.isEmpty()) {
            addError(path + ".edges", EDGE_NOT_ALLOWED, nodeLabel() + "不允许有出边");
        }
    }

    // ======================== 辅助方法 ========================

    /**
     * 生成节点定位标签，用于错误信息中标识出问题的节点。
     * <p>
     * 格式：{@code 节点名称（节点code）} 或 {@code 节点code} 或 {@code 节点N}
     * <p>
     * 示例：
     * <ul>
     *   <li>节点检查登录（check_login）</li>
     *   <li>节点start</li>
     *   <li>节点3</li>
     * </ul>
     *
     * @param code 节点编码
     * @param name 节点名称
     * @return 节点定位标签
     */
    private String nodeLabel(String code, String name) {
        if (name != null && !name.trim().isEmpty() && code != null && !code.trim().isEmpty()) {
            return "节点" + name + "（" + code + "）";
        }
        if (code != null && !code.trim().isEmpty()) {
            return "节点" + code;
        }
        if (name != null && !name.trim().isEmpty()) {
            return "节点" + name;
        }
        return "节点" + nodeIndex;
    }

    /**
     * 生成当前节点的定位标签（便捷方法）。
     *
     * @return 当前节点的定位标签
     */
    private String nodeLabel() {
        return currentNode != null ? nodeLabel(currentNode.code, currentNode.name) : "";
    }

    private void validateMaxStayCount(String path, Map<String, Object> props) {
        Object maxStayCount = props.get("maxStayCount");
        if (maxStayCount != null) {
            try {
                int value = Integer.parseInt(maxStayCount.toString());
                if (value < 1) {
                    addError(path + ".maxStayCount", INVALID_FIELD, nodeLabel() + "的maxStayCount必须 ≥ 1，当前为" + value);
                }
            } catch (NumberFormatException e) {
                addError(path + ".maxStayCount", INVALID_FIELD, nodeLabel() + "的maxStayCount必须为整数，当前为'" + maxStayCount + "'");
            }
        }
    }

    private boolean isDefaultBranch(Map<String, Object> edgeProps) {
        if (edgeProps == null) return true;
        Object expr = edgeProps.get("expression");
        if (expr == null) return true;
        if (expr instanceof String) {
            String exprStr = (String) expr;
            return exprStr.trim().isEmpty() || "null".equals(exprStr);
        }
        return false;
    }

    private void addError(String path, String code, String message) {
        errors.add(ValidationError.error(path, code, message));
    }

    // ======================== 内部类和接口 ========================

    /** 节点属性校验器接口 */
    @FunctionalInterface
    interface NodePropsValidator {
        void validate(String path, Map<String, Object> props);
    }

    /** 节点边校验器接口 */
    @FunctionalInterface
    interface NodeEdgesValidator {
        void validate(String path, List<EdgeInfo> edgeInfos);
    }

    /** 当前节点状态 */
    private static class CurrentNodeState {
        String nodeType;
        String code;
        String name;
        Map<String, Object> props;
        List<EdgeInfo> edgeInfos;
        String nodePath;
    }

    /** 边信息 */
    static class EdgeInfo {
        final String edgeType;
        final Map<String, Object> props;

        EdgeInfo(String edgeType, Map<String, Object> props) {
            this.edgeType = edgeType;
            this.props = props;
        }
    }
}
