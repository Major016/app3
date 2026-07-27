package cn.caijiajia.textengine.chat.graph.admin.service.visitor;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowStatisticType;
import com.alibaba.fastjson.JSON;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 统计收集访问者。
 * <p>
 * 在Walker遍历YAML时收集四种统计信息：
 * <ul>
 *   <li>STRUCTURE: 节点数、连线数、API数</li>
 *   <li>SLOT_VAR: 会话变量定义</li>
 *   <li>API_DATA: API数据定义</li>
 *   <li>VAR_REF: 变量引用关系</li>
 * </ul>
 *
 * @author wuyongle
 * @date 2026-05-12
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

    /** API调用总数 */
    private int apiCount = 0;

    // ==================== SLOT_VAR 统计 ====================

    /** 会话变量定义列表 */
    private List<Map<String, Object>> slotVars = new ArrayList<>();

    // ==================== API_DATA 统计 ====================

    /** API数据定义列表 */
    private List<Map<String, Object>> apiDataList = new ArrayList<>();

    // ==================== VAR_REF 统计 ====================

    /** 变量写入节点映射：varName -> writeNodeCode */
    private Map<String, String> varWriteNodes = new LinkedHashMap<>();

    /** 变量读取节点映射：varName -> Set<readNodeCode> */
    private Map<String, Set<String>> varReadNodes = new LinkedHashMap<>();

    // ==================== 当前处理状态 ====================

    /** 当前处理的节点编码 */
    private String currentNodeCode;

    /** 当前节点的属性 */
    private Map<String, Object> currentNodeProps;

    @Override
    public void enterFlow() {
        nodeCount = 0;
        edgeCount = 0;
        apiCount = 0;
        slotVars = new ArrayList<>();
        apiDataList = new ArrayList<>();
        varWriteNodes = new LinkedHashMap<>();
        varReadNodes = new LinkedHashMap<>();
    }

    @Override
    public void visitVendorParam(String name, String desc, String type) {
        String varName = "vendorParam." + name;
        varWriteNodes.put(varName, "INPUT");
    }

    @Override
    public void enterNode(String nodeType, String code, String name, Map<String, Object> props) {
        this.currentNodeCode = code;
        this.currentNodeProps = props;

        nodeCount++;

        switch (nodeType) {
            case "callApi":
                processCallApiNode(code, name, props);
                break;
            case "fillSlot":
                processFillSlotNode(code, props);
                break;
            case "subFlow":
                processSubFlowNode(code, props);
                break;
            case "reply":
                processReplyNode(code, props);
                break;
            default:
                break;
        }
    }

    @Override
    public void visitEdge(String edgeType, String nodeCode, Map<String, Object> props) {
        edgeCount++;

        if ("condition".equals(edgeType)) {
            Object expression = props.get("expression");
            if (expression != null && !"null".equals(expression.toString())) {
                extractVarRefs(expression.toString(), nodeCode);
            }
        }
    }

    @Override
    public void exitNode(String nodeType, String code) {
        this.currentNodeCode = null;
        this.currentNodeProps = null;
    }

    @Override
    public void exitFlow() {
        // 完成统计
    }

    // ==================== 节点处理方法 ====================

    @SuppressWarnings("unchecked")
    private void processCallApiNode(String code, String name, Map<String, Object> props) {
        String service = (String) props.get("service");
        if (service == null || service.isEmpty()) {
            return;
        }

        apiCount++;

        Map<String, Object> apiData = new LinkedHashMap<>();
        apiData.put("name", "svc." + service + ".output");
        apiData.put("type", "object");
        apiData.put("sourceNode", code);
        apiData.put("serviceCode", service);
        apiData.put("desc", name != null ? name + "响应" : "API响应");
        apiDataList.add(apiData);

        String outputVarName = "svc." + service + ".output";
        varWriteNodes.put(outputVarName, code);

        Object paramsObj = props.get("params");
        if (paramsObj instanceof List) {
            List<Map<String, Object>> params = (List<Map<String, Object>>) paramsObj;
            for (Map<String, Object> param : params) {
                String mode = (String) param.get("mode");
                if ("ref".equals(mode)) {
                    Object fromObj = param.get("from");
                    if (fromObj instanceof Map) {
                        Map<String, Object> from = (Map<String, Object>) fromObj;
                        String source = (String) from.get("source");
                        String path = (String) from.get("path");
                        if (source != null && path != null) {
                            addVarReadRef(source + "." + path, code);
                        }
                    }
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void processFillSlotNode(String code, Map<String, Object> props) {
        Object slotsObj = props.get("slots");
        if (!(slotsObj instanceof List)) {
            return;
        }

        List<Map<String, Object>> slots = (List<Map<String, Object>>) slotsObj;
        for (Map<String, Object> slot : slots) {
            String slotName = (String) slot.get("name");
            if (slotName == null || slotName.isEmpty()) {
                continue;
            }

            Map<String, Object> slotVar = new LinkedHashMap<>();
            slotVar.put("name", "slot." + slotName);
            slotVar.put("type", slot.get("type") != null ? slot.get("type") : "string");
            slotVar.put("source", "fillSlot");
            slotVar.put("sourceNode", code);
            slotVar.put("desc", slot.get("desc") != null ? slot.get("desc") : "");
            slotVars.add(slotVar);

            varWriteNodes.put("slot." + slotName, code);
        }
    }

    @SuppressWarnings("unchecked")
    private void processSubFlowNode(String code, Map<String, Object> props) {
        Object inputsMappingObj = props.get("inputsMapping");
        if (inputsMappingObj instanceof List) {
            List<Map<String, Object>> inputsMapping = (List<Map<String, Object>>) inputsMappingObj;
            for (Map<String, Object> mapping : inputsMapping) {
                String mode = (String) mapping.get("mode");
                if ("ref".equals(mode)) {
                    Object fromObj = mapping.get("from");
                    if (fromObj instanceof Map) {
                        Map<String, Object> from = (Map<String, Object>) fromObj;
                        String source = (String) from.get("source");
                        String path = (String) from.get("path");
                        if (source != null && path != null) {
                            addVarReadRef(source + "." + path, code);
                        }
                    }
                }
            }
        }
    }

    private void processReplyNode(String code, Map<String, Object> props) {
        Object prompt = props.get("prompt");
        if (prompt != null) {
            extractVarRefs(prompt.toString(), code);
        }

        Object reply = props.get("reply");
        if (reply != null) {
            extractVarRefs(reply.toString(), code);
        }
    }

    // ==================== 辅助方法 ====================

    private void extractVarRefs(String text, String nodeCode) {
        if (text == null || text.isEmpty()) {
            return;
        }

        Matcher matcher = VAR_REF_PATTERN.matcher(text);
        while (matcher.find()) {
            addVarReadRef(matcher.group(1), nodeCode);
        }
    }

    private void addVarReadRef(String varName, String nodeCode) {
        varReadNodes.computeIfAbsent(varName, k -> new HashSet<>()).add(nodeCode);
    }

    // ==================== 结果获取方法 ====================

    /**
     * 获取所有统计结果。
     *
     * @return 统计结果列表
     */
    public List<Map<String, Object>> getStatistics() {
        List<Map<String, Object>> result = new ArrayList<>();

        result.add(createStatistic(FlowStatisticType.STRUCTURE.getCode(), buildStructureData()));
        result.add(createStatistic(FlowStatisticType.SLOT_VAR.getCode(), slotVars));
        result.add(createStatistic(FlowStatisticType.API_DATA.getCode(), apiDataList));
        result.add(createStatistic(FlowStatisticType.VAR_REF.getCode(), buildVarRefData()));

        return result;
    }

    private Map<String, Object> createStatistic(String statType, Object statData) {
        Map<String, Object> stat = new LinkedHashMap<>();
        stat.put("statType", statType);
        stat.put("statData", JSON.toJSONString(statData));
        return stat;
    }

    private Map<String, Object> buildStructureData() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("nodeCount", nodeCount);
        data.put("edgeCount", edgeCount);
        data.put("apiCount", apiCount);
        return data;
    }

    private List<Map<String, Object>> buildVarRefData() {
        List<Map<String, Object>> result = new ArrayList<>();

        Set<String> allVars = new HashSet<>();
        allVars.addAll(varWriteNodes.keySet());
        allVars.addAll(varReadNodes.keySet());

        for (String varName : allVars) {
            Map<String, Object> varRef = new LinkedHashMap<>();
            varRef.put("varName", varName);
            varRef.put("writeNode", varWriteNodes.get(varName));

            Set<String> readers = varReadNodes.get(varName);
            varRef.put("readNodes", readers != null ? new ArrayList<>(readers) : new ArrayList<>());

            result.add(varRef);
        }

        return result;
    }
}
