package cn.caijiajia.textengine.chat.graph.admin.service.visitor;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * JSON构建访问者。
 * <p>
 * 在Walker遍历YAML时构建JSON结构，用于存储到definition_content字段。
 * <p>
 * JSON输出格式：
 * <pre>
 * {
 *   "schemaVersion": "1.0",
 *   "flowCode": "vasRefundFlow",
 *   "startNodeId": "n_start",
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
 * <p>
 * 字段映射规则：
 * <ul>
 *   <li>node.id = YAML node.code</li>
 *   <li>node.type = YAML node.nodeType (从Tag提取)</li>
 *   <li>edge.source = 来源节点code</li>
 *   <li>edge.target = YAML edge.to</li>
 *   <li>edge.type = YAML edge.edgeType (从Tag提取)</li>
 * </ul>
 *
 * @author wuyongle
 * @date 2026-05-12
 */
public class JsonBuildingVisitor implements FlowDefinitionVisitor {

    /**
     * JSON Schema版本
     */
    private static final String SCHEMA_VERSION = "1.0";

    /**
     * 流程编码
     */
    private final String flowCode;

    /**
     * 构建的JSON根对象
     */
    private final JSONObject root;

    /**
     * nodes数组
     */
    private final JSONArray nodes;

    /**
     * edges数组
     */
    private final JSONArray edges;

    /**
     * 起始节点ID（第一个进入的节点）
     */
    private String startNodeId;

    /**
     * 当前正在处理的节点编码（用于构建边的source字段）
     */
    private String currentNodeCode;

    /**
     * 构造函数。
     *
     * @param flowCode 流程编码
     */
    public JsonBuildingVisitor(String flowCode) {
        this.flowCode = flowCode;
        this.root = new JSONObject();
        this.nodes = new JSONArray();
        this.edges = new JSONArray();

        // 初始化根结构
        this.root.put("schemaVersion", SCHEMA_VERSION);
        this.root.put("flowCode", flowCode);
        this.root.put("nodes", nodes);
        this.root.put("edges", edges);
    }

    /**
     * 流程开始。
     * <p>
     * JSON结构已在构造函数中初始化。
     */
    @Override
    public void enterFlow() {
        // JSON结构已在构造函数中初始化，无需额外操作
    }

    /**
     * 访问随路变量声明。
     * <p>
     * 当前JSON规范中暂未定义vendorParams的存储位置，
     * 暂时忽略该回调。
     *
     * @param name 变量名称
     * @param desc 变量描述
     * @param type 变量类型
     */
    @Override
    public void visitVendorParam(String name, String desc, String type) {
        // 当前JSON规范暂不支持vendorParams，忽略
    }

    /**
     * 进入节点。
     * <p>
     * 构建节点JSON对象并添加到nodes数组。
     * <p>
     * 节点结构：
     * <pre>
     * {
     *   "id": "n_start",
     *   "type": "start",
     *   "name": "开始",
     *   "config": {
     *     // 节点特有属性
     *   }
     * }
     * </pre>
     *
     * @param nodeType 节点类型 (start, reply, callApi, fillSlot, judgement, subFlow, return, transferToHuman, escalate)
     * @param code     节点编码
     * @param name     节点名称
     * @param props    节点属性Map（已排除code、name、edges）
     */
    @Override
    public void enterNode(String nodeType, String code, String name, Map<String, Object> props) {
        // 记录当前节点编码（用于构建边的source字段）
        this.currentNodeCode = code;

        // 记录起始节点ID（第一个进入的节点）
        if (this.startNodeId == null) {
            this.startNodeId = code;
        }

        // 构建节点JSON对象
        JSONObject node = new JSONObject();
        node.put("id", code);
        node.put("type", nodeType);
        node.put("name", name);

        // 构建config对象（包含节点属性）
        JSONObject config = new JSONObject();
        if (props != null && !props.isEmpty()) {
            for (Map.Entry<String, Object> entry : props.entrySet()) {
                config.put(entry.getKey(), entry.getValue());
            }
        }
        node.put("config", config);

        nodes.add(node);
    }

    /**
     * 访问节点出边。
     * <p>
     * 构建边JSON对象并添加到edges数组。
     * <p>
     * 边结构：
     * <pre>
     * {
     *   "source": "n_start",
     *   "target": "n_reply_welcome",
     *   "type": "direct",
     *   "label": "...",
     *   // 其他边属性（如expression、examples）
     * }
     * </pre>
     *
     * @param edgeType 边类型 (direct, condition, userSay)
     * @param nodeCode 来源节点编码
     * @param props    边属性Map（包含to字段和其他属性）
     */
    @Override
    public void visitEdge(String edgeType, String nodeCode, Map<String, Object> props) {
        JSONObject edge = new JSONObject();
        edge.put("source", nodeCode);
        edge.put("type", edgeType);

        // 提取target（从props中的to字段）
        if (props != null && props.containsKey("to")) {
            edge.put("target", props.get("to"));
        }

        // 添加其他边属性（排除to字段，因为已映射为target）
        if (props != null && !props.isEmpty()) {
            for (Map.Entry<String, Object> entry : props.entrySet()) {
                if (!"to".equals(entry.getKey())) {
                    edge.put(entry.getKey(), entry.getValue());
                }
            }
        }

        edges.add(edge);
    }

    /**
     * 离开节点。
     * <p>
     * 清空当前节点编码。
     *
     * @param nodeType 节点类型
     * @param code     节点编码
     */
    @Override
    public void exitNode(String nodeType, String code) {
        this.currentNodeCode = null;
    }

    /**
     * 流程结束。
     * <p>
     * 将startNodeId写入根对象。
     */
    @Override
    public void exitFlow() {
        // 流程结束时，设置startNodeId
        if (this.startNodeId != null) {
            this.root.put("startNodeId", this.startNodeId);
        }
    }

    /**
     * 获取构建的JSON内容。
     *
     * @return JSON字符串
     */
    public String getDefinitionContent() {
        return JSON.toJSONString(root);
    }

    /**
     * 获取构建的JSON根对象。
     * <p>
     * 用于测试或需要直接操作JSON对象的场景。
     *
     * @return JSON根对象
     */
    public JSONObject getRoot() {
        return root;
    }

    /**
     * 获取nodes数组。
     *
     * @return nodes数组
     */
    public JSONArray getNodes() {
        return nodes;
    }

    /**
     * 获取edges数组。
     *
     * @return edges数组
     */
    public JSONArray getEdges() {
        return edges;
    }

    /**
     * 获取起始节点ID。
     *
     * @return 起始节点ID
     */
    public String getStartNodeId() {
        return startNodeId;
    }
}
