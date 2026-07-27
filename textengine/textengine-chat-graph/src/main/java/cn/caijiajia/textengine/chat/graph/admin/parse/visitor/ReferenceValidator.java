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
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.VendorParamDefinition;
import cn.caijiajia.textengine.chat.graph.dao.mapper.ApiServiceMapper;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.ApiService;
import cn.caijiajia.textengine.chat.graph.dao.pojo.Flow;
import lombok.Getter;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 引用完整性校验器。
 * <p>
 * 校验流程定义中的外部引用是否存在：
 * <ul>
 *   <li>API 服务存在性：检查 CallApiNode 引用的 API 服务是否已注册</li>
 *   <li>子流程存在性：检查 SubFlowNode 引用的子流程是否已定义</li>
 *   <li>循环引用检测：检查子流程是否与当前流程相同</li>
 * </ul>
 * <p>
 * 使用方式：
 * <pre>
 * ReferenceValidator validator = applicationContext.getBean(ReferenceValidator.class)
 *         .withCurrentFlowCode(currentFlowCode);
 * definition.accept(validator);
 * List&lt;ValidationError&gt; errors = validator.getErrors();
 * </pre>
 *
 * @author wuyongle
 * @date 2026-05-20
 */
@Getter
public class ReferenceValidator implements FlowDefinitionVisitor {

    // ==================== 结构校验状态 ====================

    /** 已收集的节点编码集合 */
    private final Set<String> nodeCodes = new LinkedHashSet<>();

    /** 已收集的边目标集合 */
    private final Set<String> edgeTargets = new LinkedHashSet<>();

    /** start节点编码 */
    private String startNodeCode;

    /** start节点计数 */
    private int startNodeCount = 0;

    /** 当前路径 */
    private String currentPath;

    /** 当前节点索引 */
    private int nodeIndex = 0;

    // ==================== 校验结果 ====================

    /** 校验错误列表 */
    private final List<ValidationError> errors = new ArrayList<>();

    // ==================== 外部依赖（用于引用完整性校验）====================

    /** 流程定义 Mapper（查询子流程是否存在） */
    private final FlowMapper flowMapper;

    /** API服务 Mapper（查询 API 服务是否存在） */
    private final ApiServiceMapper apiServiceMapper;

    /** 当前流程编码（用于循环引用检测） */
    private String currentFlowCode;

    // ==================== 构造方法 ====================

    /**
     * 构造引用完整性校验器。
     *
     * @param flowMapper        流程定义 Mapper
     * @param apiServiceMapper  API 服务 Mapper
     */
    public ReferenceValidator(FlowMapper flowMapper, ApiServiceMapper apiServiceMapper) {
        this.flowMapper = flowMapper;
        this.apiServiceMapper = apiServiceMapper;
    }

    // ==================== 运行时配置方法（链式调用）====================

    /**
     * 设置当前流程编码（用于循环引用检测）。
     *
     * @param flowCode 当前流程编码
     * @return this（链式调用）
     */
    public ReferenceValidator withCurrentFlowCode(String flowCode) {
        this.currentFlowCode = flowCode;
        return this;
    }

    // ==================== Visitor 回调实现 ====================

    @Override
    public void enterFlow(FlowDefinition definition) {
        // 重置状态
        nodeCodes.clear();
        edgeTargets.clear();
        startNodeCode = null;
        startNodeCount = 0;
        nodeIndex = 0;
        errors.clear();

        // 记录当前流程编码
        if (definition != null) {
            currentFlowCode = definition.getCode();
        }
    }

    @Override
    public void visitVendorParam(VendorParamDefinition param) {
        // vendorParam 校验已在 FlowDefinition.validateVendorParams() 中完成
        // 此处无需额外处理
    }

    @Override
    public void enterNode(FlowNode node) {
        // 设置当前路径
        currentPath = "nodes[" + nodeIndex + "]";
        nodeIndex++;

        // 节点编码唯一性校验
        String nodeCode = node.getCode();
        if (nodeCode != null && !nodeCode.trim().isEmpty()) {
            if (!nodeCodes.add(nodeCode)) {
                errors.add(ValidationError.error(
                        currentPath + ".code",
                        "节点编码 '" + nodeCode + "' 重复"));
            }
        }
    }

    @Override
    public void visitEdge(FlowEdge edge, FlowNode sourceNode) {
        // 边目标收集
        if (edge.getTo() != null) {
            edgeTargets.add(edge.getTo());
        }
    }

    @Override
    public void exitNode(FlowNode node) {
        // 节点离开时无需处理
    }

    @Override
    public void exitFlow(FlowDefinition definition) {
        // 全局校验：Start 节点唯一性
        if (startNodeCount == 0) {
            errors.add(ValidationError.error(
                    "nodes",
                    "流程必须有且仅有一个 start 节点"));
        } else if (startNodeCount > 1) {
            errors.add(ValidationError.error(
                    "nodes",
                    "流程只能有一个 start 节点，当前有 " + startNodeCount + " 个"));
        }

        // 全局校验：边目标节点存在性
        for (String target : edgeTargets) {
            if (!nodeCodes.contains(target)) {
                errors.add(ValidationError.error(
                        "edges",
                        "边的目标节点 '" + target + "' 不存在"));
            }
        }
    }

    // ==================== 节点特化回调 ====================

    @Override
    public void visitStartNode(StartNode node) {
        startNodeCount++;
        startNodeCode = node.getCode();
    }

    @Override
    public void visitReplyNode(ReplyNode node) {
        // reply 节点无需额外校验
    }

    @Override
    public void visitCallApiNode(CallApiNode node) {
        String service = node.getService();
        if (service != null && !service.isEmpty()) {
            // 引用完整性校验：API 服务是否存在
            try {
                ApiService apiService = apiServiceMapper.selectByServiceCode(service);
                if (apiService == null) {
                    errors.add(ValidationError.error(
                            currentPath + ".service",
                            node.nodeLabel() + "引用的 API 服务 '" + service + "' 不存在"));
                }
            } catch (Exception e) {
                // 查询异常时记录错误，但不中断校验
                errors.add(ValidationError.error(
                        currentPath + ".service",
                        node.nodeLabel() + "引用的 API 服务 '" + service + "' 查询失败: " + e.getMessage()));
            }
        }
    }

    @Override
    public void visitFillSlotNode(FillSlotNode node) {
        // fillSlot 节点无需额外校验
    }

    @Override
    public void visitSubFlowNode(SubFlowNode node) {
        String subFlowCode = node.getSubFlowCode();
        if (subFlowCode != null && !subFlowCode.isEmpty()) {
            // 引用完整性校验：子流程是否存在
            try {
                Flow flow = flowMapper.selectByFlowCode(subFlowCode);
                if (flow == null) {
                    errors.add(ValidationError.error(
                            currentPath + ".subFlowCode",
                            node.nodeLabel() + "引用的子流程 '" + subFlowCode + "' 不存在"));
                } else {
                    // 子流程类型校验：必须是 type=sub
                    String flowType = flow.getFlowType();
                    if (!"sub".equals(flowType)) {
                        errors.add(ValidationError.error(
                                currentPath + ".subFlowCode",
                                node.nodeLabel() + "引用的流程 '" + subFlowCode + "' 不是子流程类型，当前为'" + flowType + "'"));
                    }
                }
            } catch (Exception e) {
                // 查询异常时记录错误，但不中断校验
                errors.add(ValidationError.error(
                        currentPath + ".subFlowCode",
                        node.nodeLabel() + "引用的子流程 '" + subFlowCode + "' 查询失败: " + e.getMessage()));
            }

            // 循环引用校验（避免 A -> B -> A）
            if (currentFlowCode != null && currentFlowCode.equals(subFlowCode)) {
                errors.add(ValidationError.error(
                        currentPath + ".subFlowCode",
                        node.nodeLabel() + "引用的子流程 '" + subFlowCode + "' 与当前流程相同，将导致循环调用"));
            }
        }
    }

    @Override
    public void visitJudgementNode(JudgementNode node) {
        // judgement 节点无需额外校验
    }

    @Override
    public void visitReturnNode(ReturnNode node) {
        // return 节点无需额外校验
    }

    @Override
    public void visitTransferToHumanNode(TransferToHumanNode node) {
        // transferToHuman 节点无需额外校验
    }

    @Override
    public void visitEscalateNode(EscalateNode node) {
        String targetFlow = node.getTargetFlow();
        if (targetFlow != null && !targetFlow.isEmpty()) {
            // 引用完整性校验：目标流程是否存在
            try {
                Flow flow = flowMapper.selectByFlowCode(targetFlow);
                if (flow == null) {
                    errors.add(ValidationError.error(
                            currentPath + ".targetFlow",
                            node.nodeLabel() + "引用的目标流程 '" + targetFlow + "' 不存在"));
                } else {
                    // 目标流程类型校验：必须是 type=main
                    String flowType = flow.getFlowType();
                    if (!"main".equals(flowType)) {
                        errors.add(ValidationError.error(
                                currentPath + ".targetFlow",
                                node.nodeLabel() + "引用的目标流程 '" + targetFlow + "' 不是主流程类型，当前为'" + flowType + "'"));
                    }
                }
            } catch (Exception e) {
                // 查询异常时记录错误，但不中断校验
                errors.add(ValidationError.error(
                        currentPath + ".targetFlow",
                        node.nodeLabel() + "引用的目标流程 '" + targetFlow + "' 查询失败: " + e.getMessage()));
            }
        }
    }

    // ==================== 辅助方法 ====================

    /**
     * 设置当前路径。
     *
     * @param path 当前路径
     */
    public void setCurrentPath(String path) {
        this.currentPath = path;
    }

    /**
     * 设置当前节点索引。
     *
     * @param index 当前节点索引
     */
    public void setNodeIndex(int index) {
        this.nodeIndex = index;
    }

    /**
     * 获取校验错误列表。
     *
     * @return 校验错误列表
     */
    public List<ValidationError> getErrors() {
        return new ArrayList<>(errors);
    }

    /**
     * 判断校验是否通过。
     *
     * @return true-校验通过，false-存在错误
     */
    public boolean isValid() {
        return errors.isEmpty();
    }
}
