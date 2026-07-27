package cn.caijiajia.textengine.chat.graph.admin.parse.visitor;

import cn.caijiajia.textengine.chat.graph.admin.parse.FlowDefinition;
import cn.caijiajia.textengine.chat.graph.admin.parse.edge.FlowEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.FlowNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.VendorParamDefinition;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

/**
 * JSON构建访问者。
 * <p>
 * 在 Walker 遍历 YAML 时构建 JSON 结构，用于存储到 definition_content 字段。
 * <p>
 * JSON 输出格式：
 * <pre>
 * {
 *   "schemaVersion": "1.0",
 *   "flowCode": "vasRefundFlow",
 *   "startNodeId": "n_start",
 *   "vendorParams": [
 *     { "name": "uid", "desc": "用户ID", "type": "string" }
 *   ],
 *   "nodes": [
 *     {
 *       "id": "n_start",
 *       "type": "start",
 *       "name": "开始",
 *       "config": { ... }
 *     }
 *   ],
 *   "edges": [
 *     {
 *       "source": "n_start",
 *       "target": "n_reply_welcome",
 *       "type": "direct",
 *       "label": "..."
 *     }
 *   ]
 * }
 * </pre>
 *
 * @author wuyongle
 * @date 2026-05-19
 */
public class JsonBuildingVisitor implements FlowDefinitionVisitor {

    /** JSON Schema 版本 */
    private static final String SCHEMA_VERSION = "1.0";

    /** 流程编码 */
    private final String flowCode;

    /** 构建的 JSON 根对象 */
    private final JSONObject root;

    /** vendorParams 数组 */
    private final JSONArray vendorParams;

    /** nodes 数组 */
    private final JSONArray nodes;

    /** edges 数组 */
    private final JSONArray edges;

    /** 起始节点 ID（第一个进入的节点） */
    private String startNodeId;

    /** 当前正在处理的节点编码（用于构建边的 source 字段） */
    private String currentNodeCode;

    /**
     * 构造函数。
     *
     * @param flowCode 流程编码
     */
    public JsonBuildingVisitor(String flowCode) {
        this.flowCode = flowCode;
        this.root = new JSONObject();
        this.vendorParams = new JSONArray();
        this.nodes = new JSONArray();
        this.edges = new JSONArray();

        // 初始化根结构
        this.root.put("schemaVersion", SCHEMA_VERSION);
        this.root.put("flowCode", flowCode);
        this.root.put("vendorParams", vendorParams);
        this.root.put("nodes", nodes);
        this.root.put("edges", edges);
    }

    @Override
    public void enterFlow(FlowDefinition definition) {
        // JSON 结构已在构造函数中初始化
    }

    @Override
    public void visitVendorParam(VendorParamDefinition param) {
        JSONObject paramJson = new JSONObject();
        paramJson.put("name", param.getName());
        paramJson.put("desc", param.getDesc());
        paramJson.put("type", param.getType());
        vendorParams.add(paramJson);
    }

    @Override
    public void enterNode(FlowNode node) {
        // 记录当前节点编码
        this.currentNodeCode = node.getCode();

        // 记录起始节点 ID（第一个进入的节点）
        if (this.startNodeId == null) {
            this.startNodeId = node.getCode();
        }

        // 构建节点 JSON 对象
        JSONObject nodeJson = new JSONObject();
        nodeJson.put("id", node.getCode());
        nodeJson.put("type", node.getNodeType().getCode());
        nodeJson.put("name", node.getName());

        // 构建config对象（通过 toConfig 获取）
        JSONObject config = new JSONObject();
        if (node.toConfig() != null) {
            config = (JSONObject) JSON.toJSON(node.toConfig());
        }
        nodeJson.put("config", config);

        nodes.add(nodeJson);
    }

    @Override
    public void visitEdge(FlowEdge edge, FlowNode sourceNode) {
        // 通过 toJson() 获取边的 JSON 表示
        JSONObject edgeJson = edge.toJson();
        edgeJson.put("source", sourceNode.getCode());
        edges.add(edgeJson);
    }

    @Override
    public void exitNode(FlowNode node) {
        this.currentNodeCode = null;
    }

    @Override
    public void exitFlow(FlowDefinition definition) {
        // 流程结束时，设置 startNodeId
        if (this.startNodeId != null) {
            this.root.put("startNodeId", this.startNodeId);
        }
    }

    /**
     * 获取构建的 JSON 内容。
     *
     * @return JSON 字符串
     */
    public String getDefinitionContent() {
        return JSON.toJSONString(root);
    }

    /**
     * 获取构建的 JSON 根对象。
     *
     * @return JSON 根对象
     */
    public JSONObject getRoot() {
        return root;
    }

    /**
     * 获取 vendorParams 数组。
     *
     * @return vendorParams 数组
     */
    public JSONArray getVendorParams() {
        return vendorParams;
    }

    /**
     * 获取 nodes 数组。
     *
     * @return nodes 数组
     */
    public JSONArray getNodes() {
        return nodes;
    }

    /**
     * 获取 edges 数组。
     *
     * @return edges 数组
     */
    public JSONArray getEdges() {
        return edges;
    }

    /**
     * 获取起始节点 ID。
     *
     * @return 起始节点 ID
     */
    public String getStartNodeId() {
        return startNodeId;
    }
}
