package cn.caijiajia.textengine.chat.graph.admin.service.visitor;

import java.util.Map;

/**
 * 流程定义访问者接口。
 * <p>
 * Walker遍历YAML时的回调接口。实现此接口以处理不同类型的流程定义元素。
 * <p>
 * 遍历顺序：
 * <pre>
 * enterFlow
 *   ├─ visitVendorParam × N
 *   └─ for each node:
 *        ├─ enterNode(nodeType, code, name, props)
 *        ├─ visitEdge × M
 *        └─ exitNode(nodeType, code)
 * exitFlow
 * </pre>
 *
 * @author wuyongle
 * @date 2026-05-12
 */
public interface FlowDefinitionVisitor {

    /**
     * 流程开始。
     */
    void enterFlow();

    /**
     * 访问随路变量声明。
     *
     * @param name 变量名称
     * @param desc 变量描述
     * @param type 变量类型
     */
    void visitVendorParam(String name, String desc, String type);

    /**
     * 进入节点。
     *
     * @param nodeType 节点类型 (start, reply, callApi, fillSlot, judgement, subFlow, return, transferToHuman, escalate)
     * @param code     节点编码
     * @param name     节点名称
     * @param props    节点属性Map
     */
    void enterNode(String nodeType, String code, String name, Map<String, Object> props);

    /**
     * 访问节点出边。
     *
     * @param edgeType 边类型 (direct, condition, userSay)
     * @param nodeCode 来源节点编码
     * @param props    边属性Map
     */
    void visitEdge(String edgeType, String nodeCode, Map<String, Object> props);

    /**
     * 离开节点。
     *
     * @param nodeType 节点类型
     * @param code     节点编码
     */
    void exitNode(String nodeType, String code);

    /**
     * 流程结束。
     */
    void exitFlow();
}
