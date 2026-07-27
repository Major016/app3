package cn.caijiajia.textengine.chat.graph.engine.node.start;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.AbstractFlowNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.log.event.FlowLogEvent;
import cn.caijiajia.textengine.common.enums.csflow.DebugLogType;
import cn.caijiajia.textengine.common.log.detail.StartInputDetail;
import cn.caijiajia.textengine.common.log.detail.VarChangeDetail;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 开始节点执行器。
 *
 * @author AI
 * @date 2026-05-07
 */
@Component
public class StartNodeExecutor extends AbstractFlowNodeExecutor {

    /**
     * 获取节点类型标识。
     *
     * @return 开始节点类型
     */
    @Override
    public FlowNodeType nodeType() {
        return FlowNodeType.START;
    }

    /**
     * 执行开始节点——仅标记节点完成，无实际业务逻辑。
     *
     * @param context 执行上下文
     * @param node    编译后的节点
     * @return 节点执行结果（已完成）
     */
    @Override
    protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
        NodeExecuteResult result = NodeExecuteResult.completed(node.getId(), node.getType());
        result.getExecutionLogs().addAll(buildStartLogs(context, node));
        return result;
    }

    /**
     * 构建开始节点日志。
     *
     * @param context 当前执行上下文
     * @return 开始节点日志
     */
    private List<FlowLogEvent> buildStartLogs(FlowExecutionContext context, CompiledNode node) {
        List<FlowLogEvent> logs = new ArrayList<FlowLogEvent>();
        if (context.getUserInput() != null && !context.getUserInput().isEmpty()) {
            logs.add(FlowLogEvent.builder()
                    .nodeInstanceId(context.getCurrentNodeInstanceId())
                    .nodeCode(node.getId())
                    .nodeName(node.getName())
                    .nodeType(node.getType().getCode())
                    .flowCode(context.getFlowCode())
                    .flowName(context.getFlowName())
                    .flowVersion(context.getFlowVersion() == null ? "" : String.valueOf(context.getFlowVersion()))
                    .runMode(context.getInstanceType() == null ? "" : context.getInstanceType().getCode())
                    .seqNo(0)
                    .logType(DebugLogType.START_INPUT)
                    .title("起始入参")
                    .durationMs(0)
                    .logDetail(new StartInputDetail())
                    .build());
            logs.add(FlowLogEvent.builder()
                    .nodeInstanceId(context.getCurrentNodeInstanceId())
                    .nodeCode(node.getId())
                    .nodeName(node.getName())
                    .nodeType(node.getType().getCode())
                    .flowCode(context.getFlowCode())
                    .flowName(context.getFlowName())
                    .flowVersion(context.getFlowVersion() == null ? "" : String.valueOf(context.getFlowVersion()))
                    .runMode(context.getInstanceType() == null ? "" : context.getInstanceType().getCode())
                    .seqNo(0)
                    .logType(DebugLogType.VAR_CHANGE)
                    .title("slot.userInput")
                    .durationMs(0)
                    .logDetail(VarChangeDetail.builder()
                            .oldValue("")
                            .newValue(context.getUserInput())
                            .scopePath("slot")
                            .varSource("slot")
                            .varPath("userInput")
                            .changeType("SET")
                            .writerType("slot")
                            .build())
                    .build());
        }
        return logs;
    }
}
