package cn.caijiajia.textengine.chat.graph.admin.parse.node;

import cn.caijiajia.textengine.chat.graph.admin.parse.edge.FlowEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;
import cn.caijiajia.textengine.chat.graph.admin.parse.validation.ValidationContext;
import cn.caijiajia.textengine.chat.graph.admin.parse.visitor.FlowDefinitionVisitor;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 流程节点抽象父类。
 * <p>
 * 所有 YAML 节点类型（!<start>、!<reply> 等）都继承此类。
 * SnakeYAML 通过 TypeDescription 自动将标签映射到对应子类。
 * <p>
 * 核心职责：
 * <ul>
 *   <li>校验：validate() 校验节点自身属性，validateEdges() 校验边约束</li>
 *   <li>转换：toConfig() 转换为 JSONObject</li>
 *   <li>遍历：accept() 接受 Visitor 访问（模板方法 + 双分派）</li>
 * </ul>
 *
 * @author wuyongle
 * @date 2026-05-19
 */
@Data
public abstract class FlowNode {

    /** 节点编码 */
    protected String code;

    /** 节点名称 */
    protected String name;

    /** 节点出边列表 */
    protected List<FlowEdge> edges;

    /**
     * 获取节点类型枚举。
     *
     * @return 节点类型枚举
     */
    public abstract FlowNodeType getNodeType();

    /**
     * 校验节点自身属性。
     * <p>
     * 子类重写此方法以实现节点特定的属性校验规则。
     *
     * @param context 校验上下文
     * @return 校验错误列表
     */
    public abstract List<ValidationError> validate(ValidationContext context);

    /**
     * 校验边的类型约束。
     * <p>
     * 子类重写此方法以实现节点特定的边类型校验规则。
     * 例如：start节点只能有direct边，reply节点只能有userSay边。
     *
     * @param edge    边对象
     * @param index   边索引
     * @param context 校验上下文
     * @return 校验错误列表
     */
    protected List<ValidationError> validateEdgeConstraint(
            FlowEdge edge, int index, ValidationContext context) {
        return Collections.emptyList();
    }

    /**
     * 校验节点的边。
     * <p>
     * 遍历所有边，执行边自身校验和边类型约束校验。
     *
     * @param context 校验上下文
     * @return 校验错误列表
     */
    public List<ValidationError> validateEdges(ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        if (edges == null || edges.isEmpty()) {
            return errors;
        }
        for (int i = 0; i < edges.size(); i++) {
            FlowEdge edge = edges.get(i);
            // 更新当前路径
            String originalPath = context.getCurrentPath();
            context.setCurrentPath(originalPath + ".edges[" + i + "]");

            // 边自身校验
            errors.addAll(edge.validate(context));
            // 边类型约束校验
            errors.addAll(validateEdgeConstraint(edge, i, context));

            context.setCurrentPath(originalPath);
        }
        return errors;
    }

    /**
     * 接受单个 Visitor 访问（模板方法 + 双分派）。
     * <p>
     * 执行顺序：
     * <ol>
     *   <li>enterNode(this) - 通用回调</li>
     *   <li>dispatchTo(visitor) - 子类分派（双分派）</li>
     *   <li>遍历所有边，调用 visitEdge(edge, this)</li>
     *   <li>exitNode(this) - 通用回调</li>
     * </ol>
     *
     * @param visitor 访问者
     */
    public void accept(FlowDefinitionVisitor visitor) {
        visitor.enterNode(this);
        dispatchTo(visitor);
        if (edges != null) {
            for (FlowEdge edge : edges) {
                visitor.visitEdge(edge, this);
            }
        }
        visitor.exitNode(this);
    }

    /**
     * 接受多个 Visitor 访问。
     * <p>
     * 所有 visitor 同步遍历，确保各 visitor 的调用顺序一致。
     * <p>
     * 执行顺序：
     * <ol>
     *   <li>所有 visitor 调用 enterNode(this)</li>
     *   <li>所有 visitor 调用 dispatchTo（子类分派）</li>
     *   <li>遍历所有边，每个 visitor 都调用 visitEdge(edge, this)</li>
     *   <li>所有 visitor 调用 exitNode(this)</li>
     * </ol>
     *
     * @param visitors 访问者数组
     */
    public void accept(FlowDefinitionVisitor... visitors) {
        if (visitors == null || visitors.length == 0) {
            return;
        }

        // 所有 visitor 先 enterNode(this)
        for (FlowDefinitionVisitor visitor : visitors) {
            visitor.enterNode(this);
        }

        // 所有 visitor 调用 dispatchTo（子类分派）
        for (FlowDefinitionVisitor visitor : visitors) {
            dispatchTo(visitor);
        }

        // 遍历所有边，每个 visitor 都调用 visitEdge
        if (edges != null) {
            for (FlowEdge edge : edges) {
                for (FlowDefinitionVisitor visitor : visitors) {
                    visitor.visitEdge(edge, this);
                }
            }
        }

        // 所有 visitor 最后 exitNode(this)
        for (FlowDefinitionVisitor visitor : visitors) {
            visitor.exitNode(this);
        }
    }

    /**
     * 子类重写以实现双分派。
     * <p>
     * 默认空实现，只有需要特化处理的节点才重写。
     * 例如：CallApiNode 重写为 visitor.visitCallApiNode(this)
     *
     * @param visitor 访问者
     */
    protected void dispatchTo(FlowDefinitionVisitor visitor) {
        // 默认空实现
    }

    /**
     * 转换为配置 JSONObject。
     * <p>
     * 每个节点最清楚自己如何转换为配置对象。
     *
     * @return 配置 JSONObject
     */
    public abstract JSONObject toConfig();

    /**
     * 获取节点定位标签（用于错误信息）。
     * <p>
     * 格式：节点名称（节点code） 或 节点code 或 节点
     *
     * @return 节点定位标签
     */
    public String nodeLabel() {
        if (name != null && !name.isEmpty() && code != null && !code.isEmpty()) {
            return "节点" + name + "（" + code + "）";
        }
        if (code != null && !code.isEmpty()) {
            return "节点" + code;
        }
        return "节点";
    }

    /**
     * 校验节点基本属性（code、name）。
     * <p>
     * 供子类 validate() 方法调用。
     *
     * @param context 校验上下文
     * @return 校验错误列表
     */
    protected List<ValidationError> validateBasicProps(ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        String path = context.getCurrentPath();

        // code 必填
        if (code == null || code.trim().isEmpty()) {
            errors.add(ValidationError.error(
                    path + ".code",
                    "节点编码不能为空"));
        }

        // name 必填
        if (name == null || name.trim().isEmpty()) {
            errors.add(ValidationError.error(
                    path + ".name",
                    nodeLabel() + "的name不能为空"));
        }

        return errors;
    }
}
