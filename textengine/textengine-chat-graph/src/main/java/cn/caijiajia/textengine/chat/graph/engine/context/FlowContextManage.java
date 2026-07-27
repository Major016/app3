package cn.caijiajia.textengine.chat.graph.engine.context;

import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowInstanceStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FrameStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.InstanceType;
import cn.caijiajia.textengine.chat.graph.common.constant.RedisConstants;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowExecutionFrameMapper;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowInstanceMapper;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowNodeInstanceLogMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowExecutionFrame;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowInstance;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowNodeInstanceLog;
import cn.caijiajia.textengine.chat.graph.engine.cache.FlowDefinitionCache;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledFlowDefinition;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.context.trace.ConversationHistory;
import cn.caijiajia.textengine.chat.graph.engine.context.trace.ConversationMessage;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Deque;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 流程上下文管理器。
 * <p>
 * Redis 仅作为上下文缓存；恢复时优先读缓存，缓存过期 fallback 到数据库重建。
 *
 * @author AI
 * @date 2026-05-08
 */
@Service
public class FlowContextManage {

    private static final Logger log = LoggerFactory.getLogger(FlowContextManage.class);

    private static final String INSTANCE_KEY_PREFIX = RedisConstants.FLOW_INSTANCE_KEY_PREFIX;
    private static final String FRAME_KEY_PREFIX = RedisConstants.FLOW_FRAME_KEY_PREFIX;
    private static final String NODE_STATE_KEY_PREFIX = RedisConstants.FLOW_NODE_STATE_KEY_PREFIX;

    /** Redis 客户端，用于上下文缓存 */
    @Resource(name = "textengine")
    private RedisClient redisClient;
    /** 流程实例 Mapper */
    @Autowired
    private FlowInstanceMapper flowInstanceMapper;
    /** 执行帧 Mapper */
    @Autowired
    private FlowExecutionFrameMapper flowExecutionFrameMapper;
    /** 流程定义缓存，用于恢复帧栈时为每个帧加载对应的流程定义 */
    @Autowired
    private FlowDefinitionCache flowDefinitionCache;
    /** 节点实例日志 Mapper，用于恢复跨请求对话历史 */
    @Autowired
    private FlowNodeInstanceLogMapper flowNodeInstanceLogMapper;

    /**
     * 创建流程上下文。
     * <p>
     * 将 FlowExecutionContext 持久化到数据库，并缓存到 Redis。
     *
     * @param context      流程执行上下文
     * @param instanceType 实例类型（生产/测试）
     */
    public void createContext(FlowExecutionContext context, InstanceType instanceType) {
        FlowInstance instance = buildFlowInstance(context, instanceType);
        flowInstanceMapper.save(instance);
        saveFrameStack(context.getInstanceId(), context.getFrameStack(), context.getTenantCode());
        cacheInstance(context.getInstanceId(), instance);
    }

    /**
     * 恢复流程上下文。
     * <p>
     * 优先从 Redis 缓存恢复，缓存过期时从数据库查询重建。
     *
     * @param instanceId 流程实例ID
     * @param definition 编译后的流程定义
     * @param cmd        内部执行命令
     * @return 恢复后的 FlowExecutionContext，实例不存在时返回 null
     */
    public FlowExecutionContext restoreContext(String instanceId,
                                                CompiledFlowDefinition definition,
                                                InternalExecuteCommand cmd) {
        FlowInstance cachedInstance = getCachedInstance(instanceId);
        if (isEnded(cachedInstance)) {
            return rebuildEndedContext(cachedInstance, definition, cmd);
        }
        Deque<ExecutionFrame> cachedFrames = getCachedFrameStack(instanceId);
        if (cachedInstance != null && cachedFrames != null && !cachedFrames.isEmpty()) {
            return rebuildContext(cachedInstance, cachedFrames, definition, cmd);
        }

        FlowInstance dbInstance = flowInstanceMapper.selectByInstanceId(instanceId);
        if (dbInstance == null) {
            return null;
        }
        if (isEnded(dbInstance)) {
            cacheInstance(instanceId, dbInstance);
            return rebuildEndedContext(dbInstance, definition, cmd);
        }
        List<FlowExecutionFrame> dbFrames = flowExecutionFrameMapper.selectActiveFramesByInstanceId(instanceId);
        Deque<ExecutionFrame> frameStack = fromDbFrames(dbFrames);
        cacheInstance(instanceId, dbInstance);
        cacheFrameStack(instanceId, frameStack);
        return rebuildContext(dbInstance, frameStack, definition, cmd);
    }

    /**
     * 保存执行进度。
     * <p>
     * 在对话交互边界一次性更新当前节点、日志序号和实例状态，避免节点推进过程中频繁更新实例表。
     *
     * @param context        流程执行上下文
     * @param instanceStatus 实例状态
     */
    public void saveExecutionProgress(FlowExecutionContext context, FlowInstanceStatus instanceStatus) {
        String instanceId = context.getInstanceId();
        String status = instanceStatus == null ? FlowInstanceStatus.EXECUTING.getCode() : instanceStatus.getCode();
        flowInstanceMapper.updateExecutionProgress(instanceId, status,
                context.getCurrentNodeInstanceId(), context.getLogSeqNo());
        FlowInstance cached = getCachedInstance(instanceId);
        if (cached != null) {
            cached.setInstanceStatus(status);
            cached.setCurrentNodeInstanceId(context.getCurrentNodeInstanceId());
            cached.setLogSeqNo(context.getLogSeqNo());
            cacheInstance(instanceId, cached);
        }
        renewTtl(instanceId);
    }

    /**
     * 标记流程实例为已结束。
     * <p>
     * 更新实例状态为 ENDED，同步结束原因和结束时间到数据库及缓存。
     *
     * @param instanceId 流程实例ID
     * @param endReason  结束原因
     */
    public void markEnded(String instanceId, String endReason) {
        markEnded(null, instanceId, endReason, null);
    }

    /**
     * 标记流程实例为已结束。
     * <p>
     * 更新实例状态为 ENDED，同步结束原因、结束扩展信息和结束时间到数据库及缓存。
     *
     * @param instanceId    流程实例ID
     * @param endReason     结束原因
     * @param finishResult  结束结果，null 时使用空默认值
     */
    public void markEnded(String instanceId, String endReason, FinishResult finishResult) {
        markEnded(null, instanceId, endReason, finishResult);
    }

    /**
     * 标记流程实例为已结束。
     * <p>
     * 更新实例状态为 ENDED，同步结束原因、结束扩展信息、当前节点和日志序号。
     *
     * @param context       流程执行上下文
     * @param instanceId    流程实例ID
     * @param endReason     结束原因
     * @param finishResult  结束结果，null 时使用空默认值
     */
    public void markEnded(FlowExecutionContext context, String instanceId,
                          String endReason, FinishResult finishResult) {
        Date endTime = new Date();
        FinishResult normalizedResult = normalizeFinishResult(finishResult);
        String currentNodeInstanceId = context == null ? null : context.getCurrentNodeInstanceId();
        Integer logSeqNo = context == null ? null : context.getLogSeqNo();
        flowInstanceMapper.updateStatusByInstanceId(instanceId, FlowInstanceStatus.ENDED.getCode(),
                endReason, endTime, currentNodeInstanceId, logSeqNo, normalizedResult);
        FlowInstance cached = getCachedInstance(instanceId);
        if (cached != null) {
            cached.setInstanceStatus(FlowInstanceStatus.ENDED.getCode());
            if (currentNodeInstanceId != null) {
                cached.setCurrentNodeInstanceId(currentNodeInstanceId);
            }
            if (logSeqNo != null) {
                cached.setLogSeqNo(logSeqNo);
            }
            cached.setEndReason(endReason);
            cached.setEndTime(endTime);
            applyFinishResult(cached, normalizedResult);
            cacheInstance(instanceId, cached);
        }
        clearCachedNodeState(instanceId);
    }

    /**
     * 保存执行栈帧到数据库并更新缓存。
     * <p>
     * 使用批量 upsert 保存当前活跃栈帧，并将不在栈中的旧活跃帧标记完成。
     *
     * @param instanceId 流程实例ID
     * @param frameStack 执行帧栈
     * @param tenantCode 租户编码
     */
    public void saveFrameStack(String instanceId, Deque<ExecutionFrame> frameStack, String tenantCode) {
        List<FlowExecutionFrame> frames = new ArrayList<>();
        List<String> activeScopePaths = new ArrayList<>();
        for (ExecutionFrame frame : frameStack) {
            frames.add(toDbFrame(frame, tenantCode));
            activeScopePaths.add(frame.getScopePath());
        }
        if (!frames.isEmpty()) {
            flowExecutionFrameMapper.batchUpsert(frames);
        }
        flowExecutionFrameMapper.markInactiveFramesCompleted(instanceId, activeScopePaths);
        cacheFrameStack(instanceId, frameStack);
        renewTtl(instanceId);
    }

    /**
     * 将实例下所有执行帧标记为完成。
     * <p>
     * 流程结束后不再保留 ACTIVE 帧，避免后续恢复时重复执行最后节点。
     *
     * @param instanceId 流程实例ID
     */
    public void markAllFramesCompleted(String instanceId) {
        flowExecutionFrameMapper.markAllActiveFramesCompleted(instanceId);
        cacheFrameStack(instanceId, new ArrayDeque<ExecutionFrame>());
        renewTtl(instanceId);
    }

    /**
     * 缓存当前节点的执行状态到 Redis。
     * <p>
     * 用于跨请求恢复时保留 stayCount 等关键字段。
     *
     * @param instanceId 流程实例ID
     * @param state      当前节点执行状态，为 null 时静默跳过
     */
    public void cacheCurrentNodeState(String instanceId, NodeExecutionState state) {
        if (state == null) {
            return;
        }
        try {
            redisClient.getRedisOps().opsForValue().set(
                    NODE_STATE_KEY_PREFIX + instanceId,
                    JSON.toJSONString(state),
                    Constants.DEFAULT_CONTEXT_TTL_SECONDS,
                    TimeUnit.SECONDS);
        } catch (RuntimeException runtimeException) {
            log.warn("缓存节点执行状态失败, instanceId={}, errorType={}",
                    instanceId, runtimeException.getClass().getSimpleName());
        }
    }

    /**
     * 从 Redis 获取缓存的节点执行状态。
     * <p>
     * 缓存不存在或读取异常时返回 null，由调用方 fallback 创建新状态。
     *
     * @param instanceId 流程实例ID
     * @return 缓存的 NodeExecutionState，缓存不存在或读取异常时返回 null
     */
    public NodeExecutionState getCachedNodeState(String instanceId) {
        try {
            String json = redisClient.get(NODE_STATE_KEY_PREFIX + instanceId);
            return json == null || json.isEmpty() ? null : JSON.parseObject(json, NodeExecutionState.class);
        } catch (RuntimeException runtimeException) {
            log.warn("读取节点执行状态缓存失败, instanceId={}, errorType={}",
                    instanceId, runtimeException.getClass().getSimpleName());
            return null;
        }
    }

    /**
     * 清理当前节点执行状态缓存。
     * <p>
     * 流程已结束后不应再保留 WAITING_INPUT 快照，否则后续恢复会误判为可续执行。
     *
     * @param instanceId 流程实例ID
     */
    private void clearCachedNodeState(String instanceId) {
        try {
            redisClient.getRedisOps().delete(NODE_STATE_KEY_PREFIX + instanceId);
        } catch (RuntimeException runtimeException) {
            log.warn("清理节点执行状态缓存失败, instanceId={}, errorType={}",
                    instanceId, runtimeException.getClass().getSimpleName());
        }
    }

    /**
     * 缓存流程实例到 Redis。
     *
     * @param instanceId 流程实例ID
     * @param instance   流程实例对象
     */
    private void cacheInstance(String instanceId, FlowInstance instance) {
        try {
            redisClient.getRedisOps().opsForValue().set(
                    INSTANCE_KEY_PREFIX + instanceId,
                    JSON.toJSONString(instance),
                    Constants.DEFAULT_CONTEXT_TTL_SECONDS,
                    TimeUnit.SECONDS);
        } catch (RuntimeException runtimeException) {
            log.warn("缓存流程实例失败, instanceId={}, errorType={}",
                    instanceId, runtimeException.getClass().getSimpleName());
        }
    }

    /**
     * 从 Redis 获取缓存的流程实例。
     *
     * @param instanceId 流程实例ID
     * @return 缓存的 FlowInstance，缓存不存在或读取异常时返回 null
     */
    private FlowInstance getCachedInstance(String instanceId) {
        try {
            String json = redisClient.get(INSTANCE_KEY_PREFIX + instanceId);
            return json == null || json.isEmpty() ? null : JSON.parseObject(json, FlowInstance.class);
        } catch (RuntimeException runtimeException) {
            log.warn("读取流程实例缓存失败, instanceId={}, errorType={}",
                    instanceId, runtimeException.getClass().getSimpleName());
            return null;
        }
    }

    /**
     * 缓存执行帧栈到 Redis。
     *
     * @param instanceId 流程实例ID
     * @param frameStack 执行帧栈
     */
    private void cacheFrameStack(String instanceId, Deque<ExecutionFrame> frameStack) {
        try {
            redisClient.getRedisOps().opsForValue().set(
                    FRAME_KEY_PREFIX + instanceId,
                    JSON.toJSONString(frameStack),
                    Constants.DEFAULT_CONTEXT_TTL_SECONDS,
                    TimeUnit.SECONDS);
        } catch (RuntimeException runtimeException) {
            log.warn("缓存流程执行栈失败, instanceId={}, errorType={}",
                    instanceId, runtimeException.getClass().getSimpleName());
        }
    }

    /**
     * 从 Redis 获取缓存的执行帧栈。
     *
     * @param instanceId 流程实例ID
     * @return 缓存的执行帧栈 Deque，缓存不存在或读取异常时返回 null
     */
    private Deque<ExecutionFrame> getCachedFrameStack(String instanceId) {
        try {
            String json = redisClient.get(FRAME_KEY_PREFIX + instanceId);
            if (json == null || json.isEmpty()) {
                return null;
            }
            return new ArrayDeque<>(JSON.parseArray(json, ExecutionFrame.class));
        } catch (RuntimeException runtimeException) {
            log.warn("读取流程执行栈缓存失败, instanceId={}, errorType={}",
                    instanceId, runtimeException.getClass().getSimpleName());
            return null;
        }
    }

    /**
     * 刷新流程上下文缓存的 TTL。
     *
     * @param instanceId 流程实例ID
     */
    private void renewTtl(String instanceId) {
        try {
            redisClient.getRedisOps().expire(INSTANCE_KEY_PREFIX + instanceId, Constants.DEFAULT_CONTEXT_TTL_SECONDS, TimeUnit.SECONDS);
            redisClient.getRedisOps().expire(FRAME_KEY_PREFIX + instanceId, Constants.DEFAULT_CONTEXT_TTL_SECONDS, TimeUnit.SECONDS);
            redisClient.getRedisOps().expire(NODE_STATE_KEY_PREFIX + instanceId, Constants.DEFAULT_CONTEXT_TTL_SECONDS, TimeUnit.SECONDS);
        } catch (RuntimeException runtimeException) {
            log.warn("刷新流程上下文缓存TTL失败, instanceId={}, errorType={}",
                    instanceId, runtimeException.getClass().getSimpleName());
        }
    }

    /**
     * 构建 FlowInstance 持久化对象。
     *
     * @param context      流程执行上下文
     * @param instanceType 实例类型（生产/测试）
     * @return 构建完毕的 FlowInstance
     */
    private FlowInstance buildFlowInstance(FlowExecutionContext context, InstanceType instanceType) {
        Date now = new Date();
        return FlowInstance.builder()
                .tenantCode(defaultString(context.getTenantCode()))
                .instanceId(context.getInstanceId())
                .sessionId(context.getSessionId())
                .relatedInstanceId(context.getRelatedInstanceId())
                .flowCode(context.getFlowCode())
                .flowName(context.getFlowName())
                .flowVersion(context.getFlowVersion())
                .flowLevel(context.getFlowLevel())
                .uid(context.getUid())
                .instanceStatus(FlowInstanceStatus.EXECUTING.getCode())
                .currentNodeInstanceId(context.getCurrentNodeInstanceId())
                .logSeqNo(context.getLogSeqNo())
                .startTime(context.getStartTime())
                .endReason("")
                .errorType("")
                .finishExtra("{}")
                .transferReason("")
                .escalateTarget("")
                .escalateReason("")
                .instanceType(instanceType.getCode())
                .createdBy(Constants.SYS_USER)
                .updatedBy(Constants.SYS_USER)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    /**
     * 将 ExecutionFrame 转换为数据库持久化对象。
     *
     * @param frame      执行帧
     * @param tenantCode 租户编码
     * @return 数据库持久化对象 FlowExecutionFrame
     */
    private FlowExecutionFrame toDbFrame(ExecutionFrame frame, String tenantCode) {
        Date now = new Date();
        return FlowExecutionFrame.builder()
                .tenantCode(defaultString(tenantCode))
                .instanceId(frame.getInstanceId())
                .scopePath(frame.getScopePath())
                .stackOrder(frame.getStackOrder())
                .flowCode(frame.getFlowCode())
                .nodeInstanceId(frame.getNodeInstanceId())
                .nodeCode(frame.getNodeCode())
                .parentNodeInstanceId(frame.getParentNodeInstanceId())
                .vendorParams(JSON.toJSONString(frame.getVendorParams()))
                .slotVariables(JSON.toJSONString(frame.getSlotVariables()))
                .svcVariables(JSON.toJSONString(frame.getSvcVariables()))
                .frameStatus(resolveFrameStatus(frame).getCode())
                .createdBy(Constants.SYS_USER)
                .updatedBy(Constants.SYS_USER)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    /**
     * 将数据库记录列表转换为执行帧栈。
     *
     * @param dbFrames 数据库查询到的执行帧记录列表
     * @return 重建的执行帧栈 Deque
     */
    private Deque<ExecutionFrame> fromDbFrames(List<FlowExecutionFrame> dbFrames) {
        Deque<ExecutionFrame> frames = new ArrayDeque<>();
        if (dbFrames == null) {
            return frames;
        }
        for (FlowExecutionFrame dbFrame : dbFrames) {
            frames.addLast(ExecutionFrame.builder()
                    .instanceId(dbFrame.getInstanceId())
                    .scopePath(dbFrame.getScopePath())
                    .stackOrder(dbFrame.getStackOrder())
                    .flowCode(dbFrame.getFlowCode())
                    .nodeInstanceId(dbFrame.getNodeInstanceId())
                    .nodeCode(dbFrame.getNodeCode())
                    .parentNodeInstanceId(dbFrame.getParentNodeInstanceId())
                    .vendorParams(parseMap(dbFrame.getVendorParams()))
                    .slotVariables(parseMap(dbFrame.getSlotVariables()))
                    .svcVariables(parseMap(dbFrame.getSvcVariables()))
                    .frameStatus(resolveFrameStatus(dbFrame.getFrameStatus()))
                    .build());
        }
        return frames;
    }

    /**
     * 解析 JSON 字符串为 Map。
     * <p>
     * 用于反序列化数据库中存储的 vendorParams、slotVariables 等 JSON 字段。
     *
     * @param json JSON 字符串
     * @return 解析后的 Map，输入为空或解析异常时返回空 Map
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> parseMap(String json) {
        if (json == null || json.isEmpty()) {
            return new HashMap<>();
        }
        return JSON.parseObject(json, Map.class);
    }

    /**
     * 从数据库实例和命令参数重建 FlowExecutionContext。
     * <p>
     * 根据数据库中的实例状态和栈帧信息，结合编译后的流程定义和当前命令构造运行上下文。
     *
     * @param instance   流程实例持久化对象
     * @param frameStack 执行帧栈
     * @param definition 编译后的流程定义
     * @param cmd        内部执行命令（提供 userInput 等）
     * @return 重建后的 FlowExecutionContext
     */
    private FlowExecutionContext rebuildContext(FlowInstance instance,
                                                Deque<ExecutionFrame> frameStack,
                                                CompiledFlowDefinition definition,
                                                InternalExecuteCommand cmd) {
        fillFrameDefinitions(frameStack, definition);

        FlowExecutionContext context = FlowExecutionContext.builder()
                .definition(definition)
                .instanceId(instance.getInstanceId())
                .sessionId(instance.getSessionId())
                .flowCode(instance.getFlowCode())
                .flowName(instance.getFlowName())
                .flowVersion(instance.getFlowVersion())
                .flowLevel(instance.getFlowLevel())
                .uid(instance.getUid())
                .instanceType(InstanceType.fromCode(instance.getInstanceType()))
                .relatedInstanceId(instance.getRelatedInstanceId())
                .tenantCode(instance.getTenantCode())
                .startTime(instance.getStartTime())
                .logSeqNo(instance.getLogSeqNo())
                .userInput(cmd.getUserInput())
                .conversationHistory(loadConversationHistory(instance.getInstanceId()))
                .frameStack(frameStack)
                .build();

        ExecutionFrame topFrame = frameStack.peekLast();
        if (topFrame != null && topFrame.getNodeCode() != null) {
            CompiledFlowDefinition currentDef = topFrame.getDefinition() != null
                    ? topFrame.getDefinition() : definition;
            CompiledNode currentNode = currentDef.getNode(topFrame.getNodeCode());
            if (currentNode != null) {
                context.moveTo(topFrame.getNodeCode(), currentNode.getType());
                context.setCurrentNodeInstanceId(topFrame.getNodeInstanceId());
            }
        }

        // 恢复缓存的 NodeExecutionState（如 stayCount），跨请求续执行时保留等待状态
        NodeExecutionState cachedState = getCachedNodeState(instance.getInstanceId());
        if (cachedState != null) {
            context.setCurrentNodeState(cachedState);
        }
        return context;
    }

    /**
     * 重建已结束实例上下文。
     *
     * @param instance   流程实例持久化对象
     * @param definition 编译后的流程定义
     * @param cmd        内部执行命令
     * @return 已标记结束的上下文
     */
    private FlowExecutionContext rebuildEndedContext(FlowInstance instance,
                                                     CompiledFlowDefinition definition,
                                                     InternalExecuteCommand cmd) {
        FlowExecutionContext context = FlowExecutionContext.builder()
                .definition(definition)
                .instanceId(instance.getInstanceId())
                .sessionId(instance.getSessionId())
                .flowCode(instance.getFlowCode())
                .flowName(instance.getFlowName())
                .flowVersion(instance.getFlowVersion())
                .flowLevel(instance.getFlowLevel())
                .uid(instance.getUid())
                .instanceType(InstanceType.fromCode(instance.getInstanceType()))
                .relatedInstanceId(instance.getRelatedInstanceId())
                .tenantCode(instance.getTenantCode())
                .startTime(instance.getStartTime())
                .logSeqNo(instance.getLogSeqNo())
                .userInput(cmd.getUserInput())
                .conversationHistory(loadConversationHistory(instance.getInstanceId()))
                .frameStack(new ArrayDeque<ExecutionFrame>())
                .currentNodeInstanceId(instance.getCurrentNodeInstanceId())
                .finished(true)
                .build();
        context.finish(toFinishResult(instance));
        return context;
    }

    /**
     * 加载流程实例对应的历史消息。
     *
     * @param instanceId 流程实例ID
     * @return 对话历史，消息服务不可用时返回空历史
     */
    private ConversationHistory loadConversationHistory(String instanceId) {
        if (flowNodeInstanceLogMapper == null) {
            return ConversationHistory.builder().build();
        }
        List<FlowNodeInstanceLog> logs = flowNodeInstanceLogMapper.selectRecentConversationLogs(
                instanceId, Constants.LLM_DEFAULT_HISTORY_SIZE);
        ConversationHistory history = ConversationHistory.builder().build();
        if (logs == null || logs.isEmpty()) {
            return history;
        }
        int seqNo = 0;
        for (FlowNodeInstanceLog logRecord : logs) {
            history.addMessage(ConversationMessage.builder()
                    .seqNo(seqNo++)
                    .role(resolveMessageRole(logRecord.getLogType()))
                    .content(logRecord.getTitle())
                    .nodeInstanceId(logRecord.getNodeInstanceId())
                    .createdAt(logRecord.getEventTime())
                    .build());
        }
        return history;
    }

    /**
     * 根据日志类型解析对话角色。
     *
     * @param logType 日志类型
     * @return 对话角色
     */
    private String resolveMessageRole(String logType) {
        return cn.caijiajia.textengine.common.enums.csflow.DebugLogType.BOT_REPLY.getCode().equals(logType)
                ? Constants.MESSAGE_SOURCE_BOT : Constants.MESSAGE_SOURCE_USER;
    }

    /**
     * 判断实例是否已经结束。
     *
     * @param instance 流程实例
     * @return 已结束返回 true
     */
    private boolean isEnded(FlowInstance instance) {
        return instance != null && FlowInstanceStatus.ENDED.getCode().equals(instance.getInstanceStatus());
    }

    /**
     * 从实例持久化字段构造结束结果。
     *
     * @param instance 流程实例
     * @return 结束结果
     */
    private FinishResult toFinishResult(FlowInstance instance) {
        return FinishResult.builder()
                .endTime(instance.getEndTime())
                .endReason(resolveEndReason(instance.getEndReason()))
                .finishExtra(defaultJson(instance.getFinishExtra()))
                .transferReason(defaultString(instance.getTransferReason()))
                .escalateTarget(defaultString(instance.getEscalateTarget()))
                .escalateReason(defaultString(instance.getEscalateReason()))
                .build();
    }

    /**
     * 根据编码解析结束原因。
     *
     * @param endReason 结束原因编码
     * @return 结束原因，无法解析时返回 null
     */
    private FlowEndReason resolveEndReason(String endReason) {
        if (endReason == null || endReason.isEmpty()) {
            return null;
        }
        for (FlowEndReason reason : FlowEndReason.values()) {
            if (reason.getCode().equals(endReason)) {
                return reason;
            }
        }
        return null;
    }

    /**
     * 为帧栈中每个帧填充对应的流程定义。
     * <p>
     * 根帧使用根流程 definition，子流程帧通过 flowDefinitionCache
     * 根据 frame.flowCode 加载对应的 definition。
     * 已有 definition 的帧不重复加载（如运行时创建的子帧）。
     *
     * @param frameStack 帧栈
     * @param rootDefinition 根流程定义
     */
    private void fillFrameDefinitions(Deque<ExecutionFrame> frameStack,
                                       CompiledFlowDefinition rootDefinition) {
        for (ExecutionFrame frame : frameStack) {
            if (rootDefinition.getFlowCode().equals(frame.getFlowCode())) {
                frame.setDefinition(rootDefinition);
            } else {
                try {
                    CompiledFlowDefinition subDef = flowDefinitionCache.loadByFlowCode(
                            frame.getFlowCode(), null);
                    frame.setDefinition(subDef);
                } catch (RuntimeException runtimeException) {
                    log.warn("恢复帧定义失败, flowCode={}, 降级使用根流程定义", frame.getFlowCode(), runtimeException);
                    frame.setDefinition(rootDefinition);
                }
            }
        }
    }

    /**
     * 解析 ExecutionFrame 中的帧状态，null 时返回默认 ACTIVE。
     *
     * @param frame 执行帧
     * @return 帧状态（非 null）
     */
    private FrameStatus resolveFrameStatus(ExecutionFrame frame) {
        return frame.getFrameStatus() == null ? FrameStatus.ACTIVE : frame.getFrameStatus();
    }

    /**
     * 解析字符串类型的帧状态编码，null 或空时返回默认 ACTIVE。
     *
     * @param status 帧状态编码字符串
     * @return 帧状态
     */
    private FrameStatus resolveFrameStatus(String status) {
        return status == null || status.isEmpty() ? FrameStatus.ACTIVE : FrameStatus.fromCode(status);
    }

    /**
     * null 安全转换为空字符串。
     *
     * @param value 原始字符串值
     * @return 非 null 的原值，null 时返回空字符串
     */
    private String defaultString(String value) {
        return value == null ? "" : value;
    }

    /**
     * 规整结束结果，保证持久化字段都有非 null 默认值。
     *
     * @param finishResult 原始结束结果
     * @return 非 null 的结束结果
     */
    private FinishResult normalizeFinishResult(FinishResult finishResult) {
        FinishResult result = finishResult == null ? FinishResult.builder().build() : finishResult;
        result.setFinishExtra(defaultJson(result.getFinishExtra()));
        result.setTransferReason(defaultString(result.getTransferReason()));
        result.setEscalateTarget(defaultString(result.getEscalateTarget()));
        result.setEscalateReason(defaultString(result.getEscalateReason()));
        result.setErrorDetail(defaultString(result.getErrorDetail()));
        return result;
    }

    /**
     * 将结束结果字段同步到流程实例缓存对象。
     *
     * @param instance     流程实例缓存对象
     * @param finishResult 结束结果
     */
    private void applyFinishResult(FlowInstance instance, FinishResult finishResult) {
        instance.setErrorType(finishResult.getErrorType() == null ? "" : finishResult.getErrorType().getCode());
        instance.setFinishExtra(finishResult.getFinishExtra());
        instance.setTransferReason(finishResult.getTransferReason());
        instance.setEscalateTarget(finishResult.getEscalateTarget());
        instance.setEscalateReason(finishResult.getEscalateReason());
    }

    /**
     * null 安全转换为空 JSON 对象字符串。
     *
     * @param value 原始字符串值
     * @return 非空 JSON 对象字符串
     */
    private String defaultJson(String value) {
        return value == null || value.isEmpty() ? "{}" : value;
    }
}
