package cn.caijiajia.textengine.chat.graph.engine.node.subflow;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FrameStatus;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledFlowDefinition;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.node.config.ParamBinding;
import cn.caijiajia.textengine.chat.graph.engine.node.subflow.SubFlowNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.context.ExecutionFrame;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.AbstractFlowNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import cn.caijiajia.textengine.chat.graph.engine.cache.FlowDefinitionCache;
import cn.caijiajia.textengine.chat.graph.log.event.FlowLogEvent;
import cn.caijiajia.textengine.common.enums.csflow.DebugLogType;
import cn.caijiajia.textengine.common.log.detail.SubFlowEnterDetail;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 子流程节点执行器，将执行切换到子流程的 START 节点。
 * <p>
 * 复制父流程 vendorParams，并解析 inputsMapping 映射参数到子流程帧的 slotVariables，
 * 压入新的 ExecutionFrame 并 moveTo 子流程 START 节点，
 * 由 FlowExecutionEngine 主循环自动继续执行子流程。
 * 子流程 RETURN 节点触发 popFrame 回到父流程。
 *
 * @author AI
 * @date 2026-05-09
 */
@Component
public class SubFlowNodeExecutor extends AbstractFlowNodeExecutor {

    /** 日志记录器 */
    private static final Logger log = LoggerFactory.getLogger(SubFlowNodeExecutor.class);

    /** 流程定义缓存 */
    @Autowired
    private FlowDefinitionCache flowDefinitionCache;

    /** 变量路径解析器 */
    @Autowired
    private VariablePathResolver variablePathResolver;

    /**
     * 获取节点类型标识。
     *
     * @return 子流程节点类型
     */
    @Override
    public FlowNodeType nodeType() {
        return FlowNodeType.SUB_FLOW;
    }

    /**
     * 执行子流程节点——解析入参映射、压入子流程帧、切换到子流程 START 节点。
     * <p>
     * 1. 读取 SubFlowNodeConfig，获取 subFlowCode 和 inputsMapping
     * 2. 通过 FlowDefinitionCache 加载子流程定义
     * 3. 复制父帧 vendorParams，并将 inputsMapping 映射到子帧 slotVariables
     * 4. 标记当前帧节点代码为子流程节点
     * 5. 构建新 ExecutionFrame 压入栈顶
     * 6. moveTo 子流程 START 节点
     *
     * @param context 执行上下文
     * @param node    编译后的节点
     * @return 节点执行结果（completed，主循环自动继续子流程）
     */
    @Override
    protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
        SubFlowNodeConfig config = null;
        if (node.getConfig() != null) {
            config = node.getConfigAs(SubFlowNodeConfig.class);
        }

        if (config == null || config.getSubFlowCode() == null || config.getSubFlowCode().isEmpty()) {
            log.error("子流程节点配置缺失: nodeId={}", node.getId());
            return NodeExecuteResult.finished(node.getId(), node.getType(),
                    FlowEndReason.ERROR_EXIT_FLOW, "");
        }

        CompiledFlowDefinition subDefinition = flowDefinitionCache.loadByFlowCode(
                config.getSubFlowCode(), context.getUid());
        if (subDefinition == null) {
            log.error("子流程定义未找到: subFlowCode={}", config.getSubFlowCode());
            return NodeExecuteResult.finished(node.getId(), node.getType(),
                    FlowEndReason.ERROR_EXIT_FLOW, "");
        }

        ExecutionFrame parentFrame = context.getCurrentFrame();
        String scopePath = (parentFrame != null ? parentFrame.getScopePath() : context.getFlowCode())
                + Constants.SCOPE_PATH_SEPARATOR + config.getSubFlowCode();
        int stackOrder = parentFrame != null ? parentFrame.getStackOrder() + 1 : 1;

        Map<String, Object> subVendorParams = new HashMap<>();
        if (parentFrame != null && parentFrame.getVendorParams() != null) {
            subVendorParams.putAll(parentFrame.getVendorParams());
        }
        Map<String, Object> subSlotVariables = resolveInputParams(
                config.getInputsMapping(), context.getVariableContext());

        ExecutionFrame subFrame = ExecutionFrame.builder()
                .instanceId(context.getInstanceId())
                .scopePath(scopePath)
                .stackOrder(stackOrder)
                .flowCode(config.getSubFlowCode())
                .definition(subDefinition)
                .nodeCode(subDefinition.getStartNodeId())
                .parentNodeInstanceId(context.getCurrentNodeInstanceId())
                .vendorParams(subVendorParams)
                .slotVariables(subSlotVariables)
                .svcVariables(new HashMap<>())
                .frameStatus(FrameStatus.ACTIVE)
                .build();

        context.pushFrame(subFrame);

        CompiledNode startNode = subDefinition.getNode(subDefinition.getStartNodeId());
        FlowNodeType startNodeType = startNode != null ? startNode.getType() : FlowNodeType.START;
        context.moveTo(subDefinition.getStartNodeId(), startNodeType);

        log.info("子流程帧已压入: subFlowCode={}, scopePath={}, stackOrder={}",
                config.getSubFlowCode(), scopePath, stackOrder);

        FlowLogEvent logEvent = FlowLogEvent.builder()
                .nodeInstanceId(context.getCurrentNodeInstanceId())
                .nodeCode(node.getId())
                .nodeName(node.getName())
                .nodeType(node.getType().getCode())
                .flowCode(context.getFlowCode())
                .flowName(context.getFlowName())
                .flowVersion(context.getFlowVersion() == null ? "" : String.valueOf(context.getFlowVersion()))
                .runMode(context.getInstanceType() == null ? "" : context.getInstanceType().getCode())
                .seqNo(0)
                .logType(DebugLogType.SUB_FLOW_ENTER)
                .title("进入子流程")
                .durationMs(0)
                .logDetail(SubFlowEnterDetail.builder()
                        .subFlowCode(config.getSubFlowCode())
                        .subFlowName(subDefinition.getFlowName())
                        .subFlowVersion(String.valueOf(subDefinition.getVersion()))
                        .inputParams(JSON.toJSONString(subSlotVariables))
                        .build())
                .build();
        NodeExecuteResult result = NodeExecuteResult.completed(node.getId(), node.getType());
        result.getExecutionLogs().add(logEvent);
        return result;
    }

    /**
     * 解析 inputsMapping 参数映射。
     * <p>
     * REF 模式：从父帧变量上下文读取值
     * LITERAL 模式：使用配置中的字面量值
     * COLLECT 模式：暂不支持，跳过
     *
     * @param inputsMapping   入参映射列表
     * @param variableContext 变量上下文
     * @return 映射后的参数 Map
     */
    private Map<String, Object> resolveInputParams(List<ParamBinding> inputsMapping,
                                                    cn.caijiajia.textengine.chat.graph.engine.context.VariableContext variableContext) {
        Map<String, Object> params = new HashMap<>();
        if (inputsMapping == null || inputsMapping.isEmpty()) {
            return params;
        }

        for (ParamBinding binding : inputsMapping) {
            if (binding.getName() == null) {
                continue;
            }
            switch (binding.getMode()) {
                case REF:
                    Object refValue = variablePathResolver.resolve(binding.getFrom(), variableContext);
                    if (refValue != null) {
                        params.put(binding.getName(), refValue);
                    }
                    break;
                case LITERAL:
                    params.put(binding.getName(), binding.getValue());
                    break;
                default:
                    break;
            }
        }
        return params;
    }
}
