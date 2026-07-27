package cn.caijiajia.textengine.chat.graph.engine.node.fillslot;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.NodeExecutionState;
import cn.caijiajia.textengine.chat.graph.engine.context.node.CollectedParamsSnapshot;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.AbstractFlowNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.param.ParamCollectHelper;
import cn.caijiajia.textengine.chat.graph.engine.node.param.ParamCollectResult;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 槽位填充节点执行器，收集流程槽位变量。
 * <p>
 * 每次进入都调用 LLM 提取缺失参数，未收齐则等待用户输入，
 * 超过最大停留次数则以 STAY_COUNT_EXCEEDED 结束。
 * </p>
 *
 * @author AI
 * @since 2026-05-09
 */
@Component
public class FillSlotNodeExecutor extends AbstractFlowNodeExecutor {

    /** 日志记录器 */
    private static final Logger log = LoggerFactory.getLogger(FillSlotNodeExecutor.class);

    /** 参数采集辅助类 */
    @Autowired
    private ParamCollectHelper paramCollectHelper;

    /**
     * 返回节点类型：槽位填充。
     *
     * @return FILL_SLOT
     */
    @Override
    public FlowNodeType nodeType() {
        return FlowNodeType.FILL_SLOT;
    }

    /**
     * 执行槽位填充逻辑。
     * <p>
     * 1. 读取配置并恢复或初始化参数快照
     * 2. 调用 LLM 提取参数（followUp 模式）并写入 slot
     * 3. 判断是否收齐 → completed / waitingInput / finished(STAY_COUNT_EXCEEDED)
     * 4. 未收齐时优先使用 LLM reply 作为话术，为空时 fallback 到渲染后的采集提示
     * 5. 超限时以 final 模式二次调用 LLM 生成收口话术
     * </p>
     *
     * @param context 流程执行上下文
     * @param node    编译后节点
     * @return 节点执行结果
     */
    @Override
    protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
        FillSlotNodeConfig config = null;
        if (node.getConfig() != null) {
            config = node.getConfigAs(FillSlotNodeConfig.class);
        }

        if (config == null || config.getSlots() == null || config.getSlots().isEmpty()) {
            return NodeExecuteResult.completed(node.getId(), node.getType());
        }

        CollectedParamsSnapshot snapshot = restoreOrInitSnapshot(context, config);
        java.util.List<cn.caijiajia.textengine.chat.graph.log.event.FlowLogEvent> logs = new java.util.ArrayList<>();

        // 以 followUp 模式调用 LLM 提取参数
        ParamCollectResult collectResult = paramCollectHelper.extractAndUpdate(
                snapshot, context.getVariableContext(), config.getCollectPrompt(),
                true, context, Constants.LLM_REPLY_MODE_FOLLOW_UP);
        logs.addAll(collectResult.getExecutionLogs());

        if (paramCollectHelper.isAllFilled(collectResult.getSnapshot())) {
            persistSnapshot(context, collectResult.getSnapshot());
            NodeExecuteResult result = NodeExecuteResult.completed(node.getId(), node.getType());
            result.getExecutionLogs().addAll(logs);
            return result;
        }

        NodeExecutionState state = ensureNodeState(context);
        int stayCount = state.getStayCount() + 1;
        state.setStayCount(stayCount);
        syncCollectedParams(state, collectResult.getSnapshot());
        state.setReplyMode(Constants.LLM_REPLY_MODE_FOLLOW_UP);
        state.setMaxStayCount(config.getMaxStayCount() == null ? 0 : config.getMaxStayCount());

        if (paramCollectHelper.isStayCountExceeded(stayCount, config.getMaxStayCount())) {
            // 超限：以 final 模式二次调用 LLM 生成收口话术
                    ParamCollectResult finalResult = paramCollectHelper.extractAndUpdate(
                            collectResult.getSnapshot(), context.getVariableContext(),
                            config.getCollectPrompt(), true, context, Constants.LLM_REPLY_MODE_FINAL);
            logs.addAll(finalResult.getExecutionLogs());
            persistSnapshot(context, finalResult.getSnapshot());
            state.setReplyMode(Constants.LLM_REPLY_MODE_FINAL);

            // 话术优先级：final reply > followUp reply > 渲染采集提示
            String replyText = pickReplyText(finalResult.getReplyText(),
                    collectResult.getReplyText(), config, context);
            NodeExecuteResult result = NodeExecuteResult.finished(node.getId(), node.getType(),
                    FlowEndReason.STAY_COUNT_EXCEEDED, replyText);
            result.getExecutionLogs().addAll(logs);
            return result;
        }

        // 未收齐、未超限：话术优先级为 LLM reply > 渲染采集提示
        String replyText = pickReplyText(collectResult.getReplyText(),
                null, config, context);
        NodeExecuteResult result = NodeExecuteResult.waitingInput(node.getId(), node.getType(), replyText);
        result.getExecutionLogs().addAll(logs);
        return result;
    }

    /**
     * 持久化当前节点参数快照到节点状态。
     * <p>
     * 参数可能在完成分支或超限 final 分支中被补齐，因此所有出口都需要写入最新快照。
     * </p>
     *
     * @param context  流程执行上下文
     * @param snapshot 最新参数快照
     */
    private void persistSnapshot(FlowExecutionContext context, CollectedParamsSnapshot snapshot) {
        NodeExecutionState state = ensureNodeState(context);
        syncCollectedParams(state, snapshot);
    }

    /**
     * 选择回复文本，按优先级降级。
     * <p>
     * 优先级：primaryReply（如 LLM reply） > secondaryReply（如前一轮 LLM reply） >
     * {@link ParamCollectHelper#renderCollectPrompt renders 采集提示模板}。
     * </p>
     *
     * @param primaryReply   首选回复文本（可为 null）
     * @param secondaryReply 次选回复文本（可为 null）
     * @param config         节点配置
     * @param context        流程执行上下文
     * @return 选择的回复文本，保证非 null
     */
    private String pickReplyText(String primaryReply, String secondaryReply,
                                  FillSlotNodeConfig config, FlowExecutionContext context) {
        if (primaryReply != null && !primaryReply.isEmpty()) {
            return primaryReply;
        }
        if (secondaryReply != null && !secondaryReply.isEmpty()) {
            return secondaryReply;
        }
        return paramCollectHelper.renderCollectPrompt(
                config.getCollectPrompt(), context.getVariableContext());
    }

    /**
     * 从强类型节点上下文恢复参数快照，不存在时按节点配置初始化。
     *
     * @param context 流程执行上下文
     * @param config  槽位填充节点配置
     * @return 参数快照
     */
    private CollectedParamsSnapshot restoreOrInitSnapshot(FlowExecutionContext context,
                                                          FillSlotNodeConfig config) {
        NodeExecutionState state = context.getCurrentNodeState();
        if (state != null) {
            FillSlotNodeContext nodeContext = state.getNodeContextAs(FillSlotNodeContext.class);
            if (nodeContext != null && nodeContext.getCollectedParams() != null) {
                return nodeContext.getCollectedParams();
            }
        }
        return paramCollectHelper.initFromVariableDeclarations(config.getSlots());
    }

    /**
     * 确保当前节点执行状态存在。
     *
     * @param context 流程执行上下文
     * @return 节点执行状态
     */
    private NodeExecutionState ensureNodeState(FlowExecutionContext context) {
        if (context.getCurrentNodeState() == null) {
            context.setCurrentNodeState(NodeExecutionState.builder()
                    .flowInstanceId(context.getInstanceId())
                    .nodeInstanceId(context.getCurrentNodeInstanceId())
                    .stayCount(0)
                    .build());
        }
        return context.getCurrentNodeState();
    }

    /**
     * 同步槽位采集快照到强类型上下文和落库摘要字段。
     *
     * @param state    节点执行状态
     * @param snapshot 参数采集快照
     */
    private void syncCollectedParams(NodeExecutionState state, CollectedParamsSnapshot snapshot) {
        FillSlotNodeContext nodeContext = state.getOrCreateNodeContext(FillSlotNodeContext.class,
                FillSlotNodeContext::new);
        nodeContext.setCollectedParams(snapshot);
        state.setCollectedParams(JSON.toJSONString(snapshot));
        state.syncNodeContextJson();
    }
}
