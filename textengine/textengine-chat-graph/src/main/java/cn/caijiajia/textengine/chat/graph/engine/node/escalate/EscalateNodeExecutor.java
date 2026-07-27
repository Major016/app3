package cn.caijiajia.textengine.chat.graph.engine.node.escalate;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.context.FinishResult;
import cn.caijiajia.textengine.chat.graph.engine.node.escalate.EscalateNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.transfer.TransferToHumanNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.AbstractFlowNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.log.event.FlowLogEvent;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import cn.caijiajia.textengine.common.enums.csflow.DebugLogType;
import cn.caijiajia.textengine.common.log.detail.EscalateDetail;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 升级节点执行器，结束当前流程并标记升级。
 * <p>
 * 本期只产生结束原因和上下文信息，不自动启动目标流程。
 * </p>
 *
 * @author AI
 * @since 2026-05-09
 */
@Component
public class EscalateNodeExecutor extends AbstractFlowNodeExecutor {

    /** 模板渲染器 */
    @Autowired
    private TemplateRenderer templateRenderer;

    /** 变量路径解析器 */
    @Autowired
    private VariablePathResolver variablePathResolver;

    /**
     * 返回节点类型：升级。
     *
     * @return ESCALATE
     */
    @Override
    public FlowNodeType nodeType() {
        return FlowNodeType.ESCALATE;
    }

    /**
     * 渲染回复文案，解析升级参数，返回升级结束结果。
     * <p>
     * 参数解析失败时对应参数值置为 null，不阻断升级流程。
     * </p>
     *
     * @param context 流程执行上下文
     * @param node    编译后节点
     * @return 升级结束结果
     */
    @Override
    protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
        EscalateNodeConfig config = null;
        if (node.getConfig() != null) {
            config = node.getConfigAs(EscalateNodeConfig.class);
        }
        String replyText = "";
        if (config != null) {
            replyText = renderReply(config.getReply(), context);
            resolveParams(config, context);
        }
        NodeExecuteResult result = NodeExecuteResult.finished(node.getId(), node.getType(),
                FlowEndReason.ESCALATE, replyText);
        result.setFinishResult(FinishResult.builder()
                .escalateTarget(config == null || config.getTargetFlow() == null ? "" : config.getTargetFlow())
                .escalateReason(config == null || config.getReason() == null ? "" : config.getReason())
                .build());
        result.getExecutionLogs().add(buildLog(context, node, config));
        return result;
    }

    /**
     * 渲染回复文案模板。
     *
     * @param replyTemplate 回复模板
     * @param context       流程执行上下文
     * @return 渲染后的回复文本
     */
    private String renderReply(String replyTemplate, FlowExecutionContext context) {
        if (replyTemplate == null || replyTemplate.isEmpty()) {
            return "";
        }
        return templateRenderer.render(replyTemplate, context.getVariableContext());
    }

    /**
     * 解析升级参数，解析失败时置 null。
     *
     * @param config  升级节点配置
     * @param context 流程执行上下文
     */
    private void resolveParams(EscalateNodeConfig config, FlowExecutionContext context) {
        if (config.getParams() == null) {
            return;
        }
        Map<String, Object> resolved = new HashMap<>();
        for (TransferToHumanNodeConfig.HumanParam param : config.getParams()) {
            try {
                Object value = variablePathResolver.resolve(param.getFrom(), context.getVariableContext());
                resolved.put(param.getName(), value);
            } catch (RuntimeException runtimeException) {
                resolved.put(param.getName(), null);
            }
        }
    }

    /**
     * 构建升级日志。
     *
     * @param context 当前执行上下文
     * @param node 节点
     * @param config 节点配置
     * @return 日志事件
     */
    private FlowLogEvent buildLog(FlowExecutionContext context, CompiledNode node, EscalateNodeConfig config) {
        return FlowLogEvent.builder()
                .nodeInstanceId(context.getCurrentNodeInstanceId())
                .nodeCode(node.getId())
                .nodeName(node.getName())
                .nodeType(node.getType().getCode())
                .flowCode(context.getFlowCode())
                .flowName(context.getFlowName())
                .flowVersion(context.getFlowVersion() == null ? "" : String.valueOf(context.getFlowVersion()))
                .runMode(context.getInstanceType() == null ? "" : context.getInstanceType().getCode())
                .seqNo(0)
                .logType(DebugLogType.ESCALATE)
                .title(config == null || config.getReason() == null ? "" : config.getReason())
                .durationMs(0)
                .logDetail(EscalateDetail.builder()
                        .escalateTarget(config == null || config.getTargetFlow() == null ? "" : config.getTargetFlow())
                        .transferReason(config == null || config.getReason() == null ? "" : config.getReason())
                        .build())
                .build();
    }
}
