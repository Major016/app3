package cn.caijiajia.textengine.chat.graph.admin.parse.visitor;

import cn.caijiajia.textengine.chat.graph.admin.parse.FlowDefinition;
import cn.caijiajia.textengine.chat.graph.admin.parse.edge.FlowEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.CallApiNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.EscalateNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.FillSlotNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.FlowNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.JudgementNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.ReplyNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.ReturnNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.StartNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.SubFlowNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.TransferToHumanNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.VendorParamDefinition;

/**
 * 流程定义访问者接口。
 * <p>
 * 在 Walker 遍历 YAML 时的回调接口。实现此接口以处理不同类型的流程定义元素。
 * <p>
 * 遍历顺序：
 * <pre>
 * enterFlow(definition)
 *   ├─ visitVendorParam × N
 *   └─ for each node:
 *        ├─ enterNode(node)
 *        ├─ dispatchTo(node)  // 双分派：调用具体的 visitXxxNode 方法
 *        ├─ visitEdge × M
 *        └─ exitNode(node)
 * exitFlow(definition)
 * </pre>
 * <p>
 * 设计模式：
 * <ul>
 *   <li>模板方法：enterNode/visitEdge/exitNode 提供通用回调</li>
 *   <li>双分派：visitXxxNode 方法让节点自己选择调用哪个方法</li>
 * </ul>
 *
 * @author wuyongle
 * @date 2026-05-19
 */
public interface FlowDefinitionVisitor {

    // ======================== 通用回调 ========================

    /**
     * 流程开始。
     *
     * @param definition 流程定义
     */
    void enterFlow(FlowDefinition definition);

    /**
     * 访问随路变量声明。
     *
     * @param param 随路变量定义
     */
    void visitVendorParam(VendorParamDefinition param);

    /**
     * 进入节点（通用回调）。
     * <p>
     * 在节点特化回调之前调用。
     *
     * @param node 节点对象
     */
    void enterNode(FlowNode node);

    /**
     * 访问节点出边。
     *
     * @param edge       边对象
     * @param sourceNode 来源节点
     */
    void visitEdge(FlowEdge edge, FlowNode sourceNode);

    /**
     * 离开节点（通用回调）。
     * <p>
     * 在边遍历完成后调用。
     *
     * @param node 节点对象
     */
    void exitNode(FlowNode node);

    /**
     * 流程结束。
     *
     * @param definition 流程定义
     */
    void exitFlow(FlowDefinition definition);

    // ======================== 节点特化回调（双分派） ========================

    /**
     * 访问开始节点。
     * <p>
     * 默认空实现，子类按需重写。
     *
     * @param node 开始节点
     */
    default void visitStartNode(StartNode node) {
    }

    /**
     * 访问回复节点。
     * <p>
     * 默认空实现，子类按需重写。
     *
     * @param node 回复节点
     */
    default void visitReplyNode(ReplyNode node) {
    }

    /**
     * 访问 API 调用节点。
     * <p>
     * 默认空实现，子类按需重写。
     *
     * @param node API 调用节点
     */
    default void visitCallApiNode(CallApiNode node) {
    }

    /**
     * 访问槽位填充节点。
     * <p>
     * 默认空实现，子类按需重写。
     *
     * @param node 槽位填充节点
     */
    default void visitFillSlotNode(FillSlotNode node) {
    }

    /**
     * 访问子流程节点。
     * <p>
     * 默认空实现，子类按需重写。
     *
     * @param node 子流程节点
     */
    default void visitSubFlowNode(SubFlowNode node) {
    }

    /**
     * 访问判断节点。
     * <p>
     * 默认空实现，子类按需重写。
     *
     * @param node 判断节点
     */
    default void visitJudgementNode(JudgementNode node) {
    }

    /**
     * 访问返回节点。
     * <p>
     * 默认空实现，子类按需重写。
     *
     * @param node 返回节点
     */
    default void visitReturnNode(ReturnNode node) {
    }

    /**
     * 访问转人工节点。
     * <p>
     * 默认空实现，子类按需重写。
     *
     * @param node 转人工节点
     */
    default void visitTransferToHumanNode(TransferToHumanNode node) {
    }

    /**
     * 访问升级节点。
     * <p>
     * 默认空实现，子类按需重写。
     *
     * @param node 升级节点
     */
    default void visitEscalateNode(EscalateNode node) {
    }
}
