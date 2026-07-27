package cn.caijiajia.textengine.chat.graph.engine.node.record;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowNodeInstanceMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowNodeInstance;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.node.callapi.CallApiNodeContext;
import cn.caijiajia.textengine.chat.graph.engine.node.fillslot.FillSlotNodeContext;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.NodeExecutionState;
import cn.caijiajia.textengine.chat.graph.engine.context.ExecutionFrame;
import cn.caijiajia.textengine.chat.graph.engine.node.config.StayCountLimitedNodeConfig;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.UUID;

/**
 * 节点实例记录服务。
 * <p>
 * 管理节点实例的生命周期记录：进入、退出、失败。
 * 使用数据库同步记录节点实例，流程上下文缓存由 FlowContextManage 负责。
 *
 * @author AI
 * @date 2026-05-07
 */
@Service
public class FlowNodeInstanceRecordService {

    /** 流程节点实例 Mapper */
    @Autowired
    private FlowNodeInstanceMapper flowNodeInstanceMapper;

    /** 实例内节点执行序号计数器 */
    private final Map<String, AtomicInteger> nodeSeqCounters = new ConcurrentHashMap<>();

    /**
     * 记录节点进入。
     *
     * @param context    流程执行上下文
     * @param instanceId 流程实例ID
     * @param node       编译后的节点
     * @return 生成的节点实例ID
     */
    public String enterNode(FlowExecutionContext context, String instanceId, CompiledNode node) {
        Date now = new Date();
        NodeExecutionState state = normalizeState(context == null ? null : context.getCurrentNodeState());
        String flowCode = resolveFlowCode(context);
        FlowNodeInstance existingSnapshot = selectExistingSnapshot(instanceId, flowCode, node.getId());
        String nodeInstanceId = existingSnapshot == null
                ? generateNodeInstanceId() : existingSnapshot.getNodeInstanceId();
        int seqNo = existingSnapshot == null
                ? nextSeqNo(context, instanceId, state) : defaultInt(existingSnapshot.getSeqNo());
        FlowNodeStatus enteringStatus = initialStatus(node);
        state.setFlowInstanceId(defaultString(instanceId));
        state.setSeqNo(seqNo);
        state.setEnterTime(now);
        refreshEnteringState(state, nodeInstanceId, enteringStatus);
        fillConfigState(state, node);
        if (context != null) {
            context.setCurrentNodeState(state);
        }
        FlowNodeInstance nodeInstance = FlowNodeInstance.builder()
                .tenantCode(resolveTenantCode(context))
                .nodeInstanceId(nodeInstanceId)
                .instanceId(instanceId)
                .seqNo(seqNo)
                .flowCode(flowCode)
                .nodeCode(node.getId())
                .nodeName(defaultString(node.getName()))
                .nodeType(node.getType().getCode())
                .nodeStatus(enteringStatus.getCode())
                .enterTime(now)
                .timeCostMs(0)
                .turnTimeCosts(state.getTurnTimeCosts())
                .stayCount(state.getStayCount())
                .maxStayCount(state.getMaxStayCount())
                .replyMode(state.getReplyMode())
                .collectedParams(state.getCollectedParams())
                .edgeTakenTo(state.getEdgeTakenTo())
                .errorType("")
                .errorDetail("")
                .createdBy(Constants.SYS_USER)
                .updatedBy(Constants.SYS_USER)
                .createdAt(now)
                .updatedAt(now)
                .build();
        if (existingSnapshot == null) {
            flowNodeInstanceMapper.save(nodeInstance);
        } else {
            flowNodeInstanceMapper.updateEnterSnapshot(nodeInstance);
        }
        return nodeInstanceId;
    }

    /**
     * 查询当前节点的已有快照。
     *
     * @param instanceId 流程实例ID
     * @param flowCode   流程编码
     * @param nodeCode   节点编码
     * @return 已有快照，不存在时返回 null
     */
    private FlowNodeInstance selectExistingSnapshot(String instanceId, String flowCode, String nodeCode) {
        List<FlowNodeInstance> snapshots = flowNodeInstanceMapper.selectLatestSnapshot(
                defaultString(instanceId), defaultString(flowCode), defaultString(nodeCode));
        if (snapshots == null || snapshots.isEmpty()) {
            return null;
        }
        return snapshots.get(0);
    }

    /**
     * 刷新进入节点时的运行状态。
     * <p>
     * 跨请求重入等待节点时，缓存中的 {@link FlowNodeStatus#WAITING_INPUT}
     * 是执行器区分首次进入和续执行的依据。
     * 因此进入节点只刷新非等待状态，等待状态保留到执行器消费，节点实例 ID 由
     * {@link FlowExecutionContext#bindCurrentNodeInstance(String)} 在进入后统一绑定。
     *
     * @param state          当前节点运行状态
     * @param nodeInstanceId 本轮新建的节点实例 ID
     * @param enteringStatus 当前节点类型对应的进入态
     */
    private void refreshEnteringState(NodeExecutionState state, String nodeInstanceId,
                                      FlowNodeStatus enteringStatus) {
        if (FlowNodeStatus.WAITING_INPUT.equals(state.getNodeStatus())) {
            return;
        }
        state.setNodeInstanceId(nodeInstanceId);
        state.setNodeStatus(enteringStatus);
    }

    /**
     * 记录节点退出。
     *
     * @param context        流程执行上下文
     * @param nodeInstanceId 节点实例ID
     * @param nodeStatus     节点状态
     * @param timeCostMs     耗时
     */
    public void exitNode(FlowExecutionContext context, String nodeInstanceId, String nodeStatus, Integer timeCostMs) {
        Date now = new Date();
        NodeExecutionState state = normalizeState(context == null ? null : context.getCurrentNodeState());
        state.setNodeInstanceId(defaultString(nodeInstanceId));
        state.setNodeStatus(resolveNodeStatus(nodeStatus));
        state.setExitTime(now);
        if (context != null) {
            context.setCurrentNodeState(state);
        }
        flowNodeInstanceMapper.updateStatusByNodeInstanceId(nodeInstanceId, nodeStatus, now,
                defaultInt(timeCostMs), state);
    }

    /**
     * 记录节点失败。
     *
     * @param context        流程执行上下文
     * @param nodeInstanceId 节点实例ID
     * @param errorType      错误类型
     * @param errorDetail    错误详情
     * @param timeCostMs     耗时
     */
    public void failNode(FlowExecutionContext context, String nodeInstanceId,
                         String errorType, String errorDetail, Integer timeCostMs) {
        Date now = new Date();
        NodeExecutionState state = normalizeState(context == null ? null : context.getCurrentNodeState());
        state.setNodeInstanceId(defaultString(nodeInstanceId));
        state.setNodeStatus(FlowNodeStatus.FAILED);
        state.setExitTime(now);
        state.setErrorDetail(defaultString(errorDetail));
        if (context != null) {
            context.setCurrentNodeState(state);
        }
        flowNodeInstanceMapper.updateFailureByNodeInstanceId(
                nodeInstanceId, FlowNodeStatus.FAILED.getCode(), now, defaultString(errorType),
                defaultString(errorDetail), defaultInt(timeCostMs), state);
    }

    /**
     * 记录节点实际路由到的目标节点。
     *
     * @param nodeInstanceId 节点实例ID
     * @param edgeTakenTo    实际路由目标节点编码
     */
    public void recordEdgeTakenTo(String nodeInstanceId, String edgeTakenTo) {
        if (nodeInstanceId == null || nodeInstanceId.isEmpty()) {
            return;
        }
        flowNodeInstanceMapper.updateEdgeTakenToByNodeInstanceId(
                nodeInstanceId, defaultString(edgeTakenTo), new Date());
    }

    /**
     * 根据节点类型确定进入节点时的初始状态。
     *
     * @param node 编译后的节点
     * @return 节点初始状态
     */
    private FlowNodeStatus initialStatus(CompiledNode node) {
        switch (node.getType()) {
            case REPLY:
                return FlowNodeStatus.RENDERING_REPLY;
            case CALL_API:
                return FlowNodeStatus.CALLING_SERVICE;
            case FILL_SLOT:
                return FlowNodeStatus.COLLECTING;
            default:
                return FlowNodeStatus.COMPLETED;
        }
    }

    /**
     * 生成节点实例 ID。
     *
     * @return 节点实例 ID
     */
    private String generateNodeInstanceId() {
        return Constants.NODE_INSTANCE_ID_PREFIX + System.currentTimeMillis() + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    /**
     * 规整节点执行状态，保证落库字段非 null。
     *
     * @param state 原始节点执行状态
     * @return 非 null 的节点执行状态
     */
    private NodeExecutionState normalizeState(NodeExecutionState state) {
        NodeExecutionState normalized = state == null ? NodeExecutionState.builder().build() : state;
        normalized.setFlowInstanceId(defaultString(normalized.getFlowInstanceId()));
        normalized.setNodeInstanceId(defaultString(normalized.getNodeInstanceId()));
        normalized.setSeqNo(defaultInt(normalized.getSeqNo()));
        normalized.setNodeCode(defaultString(normalized.getNodeCode()));
        normalized.setStayCount(defaultInt(normalized.getStayCount()));
        normalized.setMaxStayCount(defaultInt(normalized.getMaxStayCount()));
        normalized.setCollectedParams(defaultString(normalized.getCollectedParams()));
        normalized.setNodeContextType(defaultString(normalized.getNodeContextType()));
        normalized.setNodeContextJson(defaultString(normalized.getNodeContextJson()));
        normalized.setReplyMode(defaultString(normalized.getReplyMode()));
        normalized.setEdgeTakenTo(defaultString(normalized.getEdgeTakenTo()));
        normalized.setTurnTimeCosts(defaultJsonArray(normalized.getTurnTimeCosts()));
        normalized.setErrorDetail(defaultString(normalized.getErrorDetail()));
        return normalized;
    }

    /**
     * 从节点配置填充可持久化的运行状态字段。
     *
     * @param state 节点执行状态
     * @param node  编译后的节点
     */
    private void fillConfigState(NodeExecutionState state, CompiledNode node) {
        if (node == null || node.getConfig() == null) {
            if (node != null) {
                state.setNodeCode(defaultString(node.getId()));
            }
            return;
        }
        state.setNodeCode(defaultString(node.getId()));
        if (node.getConfig() instanceof StayCountLimitedNodeConfig) {
            StayCountLimitedNodeConfig stayCountConfig = (StayCountLimitedNodeConfig) node.getConfig();
            state.setMaxStayCount(defaultInt(stayCountConfig.getMaxStayCount()));
        }
        switch (node.getType()) {
            case CALL_API:
                syncCallApiContext(state);
                break;
            case FILL_SLOT:
                syncFillSlotContext(state);
                break;
            default:
                break;
        }
    }

    /**
     * 将 FillSlot 节点强类型上下文同步到摘要字段。
     *
     * @param state 节点执行状态
     */
    private void syncFillSlotContext(NodeExecutionState state) {
        FillSlotNodeContext nodeContext = state.getNodeContextAs(FillSlotNodeContext.class);
        if (nodeContext != null && nodeContext.getCollectedParams() != null) {
            state.setCollectedParams(JSON.toJSONString(nodeContext.getCollectedParams()));
        }
        state.syncNodeContextJson();
    }

    /**
     * 将 CallApi 节点强类型上下文同步到摘要字段。
     *
     * @param state 节点执行状态
     */
    private void syncCallApiContext(NodeExecutionState state) {
        CallApiNodeContext nodeContext = state.getNodeContextAs(CallApiNodeContext.class);
        if (nodeContext != null && nodeContext.getCollectedParams() != null) {
            state.setCollectedParams(JSON.toJSONString(nodeContext.getCollectedParams()));
        }
        state.syncNodeContextJson();
    }

    /**
     * 获取实例内下一个节点执行序号。
     *
     * @param context    流程执行上下文
     * @param instanceId 流程实例ID
     * @param state      节点执行状态
     * @return 节点执行序号
     */
    private int nextSeqNo(FlowExecutionContext context, String instanceId, NodeExecutionState state) {
        String counterKey = defaultString(instanceId);
        return nodeSeqCounters.computeIfAbsent(counterKey, key -> new AtomicInteger(0)).incrementAndGet();
    }

    /**
     * 解析当前节点所属流程编码。
     *
     * @param context 流程执行上下文
     * @return 流程编码
     */
    private String resolveFlowCode(FlowExecutionContext context) {
        if (context == null) {
            return "";
        }
        ExecutionFrame frame = context.getCurrentFrame();
        if (frame != null && frame.getFlowCode() != null) {
            return frame.getFlowCode();
        }
        return defaultString(context.getFlowCode());
    }

    /**
     * 解析租户编码。
     *
     * @param context 流程执行上下文
     * @return 租户编码
     */
    private String resolveTenantCode(FlowExecutionContext context) {
        return context == null ? Constants.DEFAULT_TENANT_CODE : defaultString(context.getTenantCode());
    }

    /**
     * 获取非 null 字符串。
     *
     * @param value 原始字符串
     * @return 非 null 字符串
     */
    private String defaultString(String value) {
        return value == null ? "" : value;
    }

    /**
     * 获取非 null 整数。
     *
     * @param value 原始整数
     * @return 非 null 整数
     */
    private Integer defaultInt(Integer value) {
        return value == null ? 0 : value;
    }

    /**
     * 获取非 null JSON 数组字符串。
     *
     * @param value 原始 JSON 数组字符串
     * @return 非 null JSON 数组字符串
     */
    private String defaultJsonArray(String value) {
        return value == null || value.isEmpty() ? "[]" : value;
    }

    /**
     * 根据编码解析节点状态。
     *
     * @param nodeStatus 节点状态编码
     * @return 节点状态，无法解析时返回 COMPLETED
     */
    private FlowNodeStatus resolveNodeStatus(String nodeStatus) {
        for (FlowNodeStatus status : FlowNodeStatus.values()) {
            if (status.getCode().equals(nodeStatus)) {
                return status;
            }
        }
        return FlowNodeStatus.COMPLETED;
    }
}
