package cn.caijiajia.textengine.chat.graph.admin.parse;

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
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;
import cn.caijiajia.textengine.chat.graph.admin.parse.validation.ValidationContext;
import cn.caijiajia.textengine.chat.graph.admin.parse.visitor.FlowDefinitionVisitor;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.VendorParamDefinition;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 流程定义根对象。
 * <p>
 * 对应 YAML 根节点，包含流程元信息、随路变量和节点列表。
 * SnakeYAML 通过 TypeDescription 自动将 YAML 解析为此类实例。
 * <p>
 * 核心职责：
 * <ul>
 *   <li>校验：validate() 执行完整校验（全局校验 + 节点校验）</li>
 *   <li>遍历：accept() 接受 Visitor 访问</li>
 * </ul>
 *
 * @author wuyongle
 * @date 2026-05-19
 */
@Data
public class FlowDefinition {

    /** 流程编码 */
    private String code;

    /** 流程名称 */
    private String name;

    /** 随路变量声明 */
    private List<VendorParamDefinition> vendorParams;

    /** 流程节点列表 */
    private List<FlowNode> nodes;

    /**
     * 执行基础校验（不依赖外部服务）。
     * <p>
     * 校验顺序：
     * <ol>
     *   <li>vendorParams 校验（名称唯一性、类型有效性）</li>
     *   <li>节点遍历校验（基本属性、节点特有属性、边约束）</li>
     *   <li>全局校验（start节点唯一性、边目标存在性、孤立节点检测）</li>
     * </ol>
     *
     * @return 校验错误列表，为空表示校验通过
     */
    public List<ValidationError> validateProps() {
        ValidationContext context = new ValidationContext();
        List<ValidationError> errors = new ArrayList<>();

        // 1. 校验 vendorParams
        errors.addAll(validateVendorParams(context));

        // 2. 校验各节点
        if (nodes != null) {
            for (int i = 0; i < nodes.size(); i++) {
                FlowNode node = nodes.get(i);
                context.setCurrentPath("nodes[" + i + "]");
                context.setNodeIndex(i);

                // 节点为空，不支持改自定义标签
                if (node == null) {
                    continue;
                }

                // 节点编码唯一性
                String nodeCode = node.getCode();
                if (nodeCode != null && !nodeCode.trim().isEmpty()) {
                    if (!context.addNodeCode(nodeCode)) {
                        errors.add(ValidationError.error(
                                context.getCurrentPath() + ".code",
                                "节点编码 '" + nodeCode + "' 重复"));
                    }
                }

                // start节点计数
                if (FlowNodeType.START.equals(node.getNodeType())) {
                    context.incrementStartNodeCount();
                    context.setStartNodeCode(node.getCode());
                }

                // 节点自身校验
                errors.addAll(node.validate(context));

                // 边校验
                errors.addAll(node.validateEdges(context));

                // 收集边目标，同时记录边的完整路径
                if (node.getEdges() != null) {
                    for (int edgeIdx = 0; edgeIdx < node.getEdges().size(); edgeIdx++) {
                        cn.caijiajia.textengine.chat.graph.admin.parse.edge.FlowEdge edge = node.getEdges().get(edgeIdx);
                        if (edge.getTo() != null) {
                            String edgePath = context.getCurrentPath() + ".edges[" + edgeIdx + "].to";
                            context.addTarget(edge.getTo(), edgePath);
                        }
                    }
                }
            }
        }

        // 3. 全局校验
        errors.addAll(validateGlobal(context, nodes));

        return errors;
    }

    /**
     * 校验 vendorParams。
     *
     * @param context 校验上下文
     * @return 校验错误列表
     */
    private List<ValidationError> validateVendorParams(ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();

        if (vendorParams == null || vendorParams.isEmpty()) {
            return errors;
        }

        Set<String> names = new HashSet<>();
        for (int i = 0; i < vendorParams.size(); i++) {
            VendorParamDefinition param = vendorParams.get(i);
            if (param == null) {
                continue;
            }

            String path = "vendorParams[" + i + "]";
            String name = param.getName();
            String type = param.getType();

            // name 必填
            if (name == null || name.trim().isEmpty()) {
                errors.add(ValidationError.error(
                        path + ".name",
                        "随路变量名称不能为空"));
                continue;
            }

            // name 唯一性
            if (!names.add(name)) {
                errors.add(ValidationError.error(
                        path + ".name",
                        "随路变量名称 '" + name + "' 重复"));
            }

            // type 有效性校验
            if (type != null && !type.trim().isEmpty()) {
                String typeStr = type.trim();
                if (!"string".equals(typeStr) && !"number".equals(typeStr)
                        && !"boolean".equals(typeStr) && !"object".equals(typeStr)
                        && !"array".equals(typeStr)) {
                    errors.add(ValidationError.error(
                            path + ".type",
                            "随路变量 '" + name + "' 的类型必须为 string/number/boolean/object/array，当前为 '" + typeStr + "'"));
                }
            }
        }

        return errors;
    }

    /**
     * 全局校验。
     *
     * @param context 校验上下文
     * @param nodes   节点列表（用于获取正确的索引）
     * @return 校验错误列表
     */
    private List<ValidationError> validateGlobal(ValidationContext context, List<FlowNode> nodes) {
        List<ValidationError> errors = new ArrayList<>();

        // nodes 必须非空
        if (context.getNodeCodes().isEmpty()) {
            errors.add(ValidationError.error(
                    "nodes",
                    "流程节点列表不能为空"));
            return errors;  // 节点为空时，后续校验无意义
        }

        // 有且仅有一个start节点
        if (context.getStartNodeCount() == 0) {
            errors.add(ValidationError.error(
                    "nodes",
                    "流程必须有且仅有一个start节点"));
        } else if (context.getStartNodeCount() > 1) {
            errors.add(ValidationError.error(
                    "nodes",
                    "流程只能有一个start节点，当前有" + context.getStartNodeCount() + "个"));
        }

        // 所有边目标节点存在，使用精确的边路径
        for (String target : context.getEdgeTargets()) {
            if (!context.containsNodeCode(target)) {
                List<String> paths = context.getEdgeSourcePaths(target);
                for (String path : paths) {
                    errors.add(ValidationError.error(
                            path,
                            "边目标节点 '" + target + "' 不存在"));
                }
            }
        }

        // 无孤立节点（使用原始节点列表索引）
        if (nodes != null) {
            for (int i = 0; i < nodes.size(); i++) {
                FlowNode node = nodes.get(i);
                if (node == null) {
                    continue;
                }
                String nodeCode = node.getCode();
                if (nodeCode != null && !nodeCode.trim().isEmpty() && context.isOrphanNode(nodeCode)) {
                    errors.add(ValidationError.error(
                            "nodes[" + i + "]",
                            "节点 '" + nodeCode + "' 无入边，为孤立节点"));
                }
            }
        }

        return errors;
    }

    /**
     * 接受 Visitor 访问。
     * <p>
     * 遍历顺序：
     * <ol>
     *   <li>enterFlow(this)</li>
     *   <li>遍历 vendorParams，调用 visitVendorParam(param)</li>
     *   <li>遍历 nodes，调用 node.accept(visitor)</li>
     *   <li>exitFlow(this)</li>
     * </ol>
     *
     * @param visitor 访问者
     */
    public void accept(FlowDefinitionVisitor visitor) {
        visitor.enterFlow(this);

        if (vendorParams != null) {
            for (VendorParamDefinition param : vendorParams) {
                visitor.visitVendorParam(param);
            }
        }

        if (nodes != null) {
            for (FlowNode node : nodes) {
                if (node != null) {
                    node.accept(visitor);
                }
            }
        }

        visitor.exitFlow(this);
    }

    /**
     * 接受多个 Visitor 访问。
     * <p>
     * 所有 visitor 同步遍历，确保各 visitor 的调用顺序一致。
     * <p>
     * 遍历顺序：
     * <ol>
     *   <li>所有 visitor 调用 enterFlow(this)</li>
     *   <li>遍历 vendorParams，每个 visitor 都调用 visitVendorParam(param)</li>
     *   <li>遍历 nodes，每个 node 接受所有 visitor</li>
     *   <li>所有 visitor 调用 exitFlow(this)</li>
     * </ol>
     *
     * @param visitors 访问者数组
     */
    public void accept(FlowDefinitionVisitor... visitors) {
        if (visitors == null || visitors.length == 0) {
            return;
        }

        // 所有 visitor 先 enterFlow(this)
        for (FlowDefinitionVisitor visitor : visitors) {
            visitor.enterFlow(this);
        }

        // 遍历 vendorParams，每个 visitor 都调用 visitVendorParam
        if (vendorParams != null) {
            for (VendorParamDefinition param : vendorParams) {
                for (FlowDefinitionVisitor visitor : visitors) {
                    visitor.visitVendorParam(param);
                }
            }
        }

        // 遍历 nodes，每个 node 接受所有 visitor
        if (nodes != null) {
            for (FlowNode node : nodes) {
                if (node != null) {
                    node.accept(visitors);
                }
            }
        }

        // 所有 visitor 最后 exitFlow(this)
        for (FlowDefinitionVisitor visitor : visitors) {
            visitor.exitFlow(this);
        }
    }

}
