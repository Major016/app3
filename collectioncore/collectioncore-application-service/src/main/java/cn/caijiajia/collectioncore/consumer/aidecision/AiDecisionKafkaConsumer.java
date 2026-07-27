package cn.caijiajia.collectioncore.consumer.aidecision;

import cn.caijiajia.collectioncore.common.req.aiaction.AiDecisionActionReq;
import cn.caijiajia.collectioncore.common.req.aidecision.CerebellumAction;
import cn.caijiajia.collectioncore.common.req.aidecision.CerebellumNextAction;
import cn.caijiajia.collectioncore.common.req.aidecision.CerebellumResultMessage;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.configuration.SwitchConfigs;
import cn.caijiajia.collectioncore.domain.bo.aidecision.DecisionCallbackLogBo;
import cn.caijiajia.collectioncore.domain.bo.aidecision.ExecutionTimelineBo;
import cn.caijiajia.collectioncore.domain.enums.aidecision.ExecutionTimelineStatus;
import cn.caijiajia.collectioncore.domain.enums.aidecision.TriggerType;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.EventDecisionRecord;
import cn.caijiajia.collectioncore.repository.aidecision.DecisionCallbackLogRepository;
import cn.caijiajia.collectioncore.repository.aidecision.EventDecisionRecordRepository;
import cn.caijiajia.collectioncore.repository.aidecision.ExecutionTimelineRepository;
import cn.caijiajia.collectioncore.service.aiaction.AiDecisionActionService;
import cn.caijiajia.kafka.api.MQConsumerFactory;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.text.ParseException;
import java.util.*;

/**
 * 消费小脑异步kafka消息
 * @Author: pf
 * @Date: 2026/05/11 10:02
 */
@Component
@Slf4j
public class AiDecisionKafkaConsumer implements SmartInitializingSingleton {

    @Autowired
    private MQConsumerFactory factory;

    @Autowired
    private Configs configs;

    @Autowired
    private SwitchConfigs switchConfigs;

    @Resource(name = "collectioncore")
    private RedisClient redisClient;

    @Resource
    private DistributedLock distributedLock;

    @Autowired
    private DecisionCallbackLogRepository decisionCallbackLogRepository;

    @Autowired
    private ExecutionTimelineRepository executionTimelineRepository;

    @Autowired
    private EventDecisionRecordRepository eventDecisionRecordRepository;

    @Autowired
    private AiDecisionActionService aiDecisionActionService;

    /**
     * kafka 消息消费
     * //系统配置：并发消费是1保障顺序消费
     */
    @Override
    public void afterSingletonsInstantiated() {
        String topic = configs.getKafkaConf().get("cerebellumTopic");
        String groupId = "collectioncore";
        String clusterName =  configs.getKafkaConf().get("clusterName");
        try {
            factory.buildMQAutoConsumer(clusterName, topic, groupId, msg -> {
                try {
                    log.info("Auto consume kafka message: {}.", JSON.toJSONString(msg, SerializerFeature.PrettyFormat));

                    // 1、获取小脑返回的异步结果数据
                    byte[] msgBody = msg.getValue();
                    if (msgBody.length == 0) {
                        log.warn("Kafka 消息体为空，跳过处理");
                        return true;
                    }

                    // 解析消息体为 DTO
                    CerebellumResultMessage data = JSON.parseObject(msgBody, CerebellumResultMessage.class);
                    if (data == null) {
                        log.warn("Kafka 消息解析结果为 null，跳过处理: {}", new String(msgBody));
                        return true;
                    }

                    String actionSerial = data.getActionSerial();
                    String caseId = data.getCaseId();
                    Integer respCode = data.getRespCode();
                    String respMsg = data.getRespMsg();
                    List<CerebellumAction> actions = data.getActions();
                    CerebellumNextAction nextAction = data.getNextAction();
                    String uid = data.getUid();

                    if (StringUtils.isBlank(actionSerial) || StringUtils.isBlank(caseId)) {
                        log.warn("Kafka 消息缺少 action_serial 或 case_id，跳过处理: {}", new String(msgBody));
                        return true;
                    }

                    ExecutionTimelineBo currentTimelineBo = executionTimelineRepository.findByActionSerial(actionSerial);
                    EventDecisionRecord eventDecisionRecord = null;
                    boolean eventCallback = false;
                    Date actualTime = null;
                    if (Objects.nonNull(currentTimelineBo)) {
                        actualTime = currentTimelineBo.getActualTime();
                    } else {
                        eventDecisionRecord = eventDecisionRecordRepository.queryByActionSerial(actionSerial);
                        if (Objects.nonNull(eventDecisionRecord)) {
                            eventCallback = true;
                            actualTime = eventDecisionRecord.getActualTime();
                        }
                    }

                    if (Objects.isNull(currentTimelineBo) && Objects.isNull(eventDecisionRecord)) {
                        log.warn("未找到 actionSerial 对应的决策触发记录，跳过处理: caseId={}, actionSerial={}",
                                caseId, actionSerial);
                        return true;
                    }

                    // 判断当前消费时间和实际触发时间，超过阈值则按来源标记 SKIPPED。
                    if (actualTime != null) {
                        long diffMinutes = (System.currentTimeMillis() - actualTime.getTime()) / (1000 * 60);
                        int timeoutMinutes = configs.getDecisionCallbackTimeoutMinutes();
                        if (diffMinutes > timeoutMinutes) {
                            log.warn("回调消息超时，跳过处理并标记 SKIPPED: caseId={}, actionSerial={}, actualTime={}, 距今{}分钟, 阈值={}分钟",
                                    caseId, actionSerial, actualTime, diffMinutes, timeoutMinutes);
                            if (eventCallback) {
                                eventDecisionRecordRepository.markAsSkippedByActionSerial(actionSerial);
                            } else {
                                executionTimelineRepository.markAsSkippedByActionSerial(actionSerial);
                            }
                            return true;
                        }
                    } else {
                        log.warn("未找到 actionSerial 对应的 actual_time，跳过超时判断: caseId={}, actionSerial={}, eventCallback={}",
                                caseId, actionSerial, eventCallback);
                    }

                    // 幂等判断：同一 action_serial 不重复处理
                    if (decisionCallbackLogRepository.existsByActionSerial(actionSerial)) {
                        log.info("回调日志已存在，跳过重复处理: actionSerial={}", actionSerial);
                        return true;
                    }

                    // 2、解析kafka返回的数据 落入表 decision_callback_log
                    DecisionCallbackLogBo callbackLogBo = new DecisionCallbackLogBo();
                    callbackLogBo.setCaseId(caseId);
                    callbackLogBo.setActionSerial(actionSerial);
                    callbackLogBo.setResponseJson(JSON.toJSONString(data));
                    callbackLogBo.setRespCode(respCode);
                    callbackLogBo.setRespMsg(respMsg);
                    callbackLogBo.setCreatedBy("KAFKA_CONSUMER");
                    callbackLogBo.setUpdatedBy("KAFKA_CONSUMER");
                    decisionCallbackLogRepository.insert(callbackLogBo);
                    log.info("写入回调日志: caseId={}, actionSerial={}, respCode={}", caseId, actionSerial, respCode);

                    // 3、如果消息的 actions 字段有值需要立刻调用 AiDecisionActionService 的 executeAction 方法
                    if (CollectionUtils.isNotEmpty(actions)) {
                        for (CerebellumAction action : actions) {
                            if (action == null) {
                                log.warn("actions 列表中存在 null 元素，跳过");
                                continue;
                            }

                            String actionId = action.getActionId();
                            String actionType = action.getActionType();

                            if (StringUtils.isBlank(actionId) || StringUtils.isBlank(actionType)) {
                                log.warn("action 缺少 actionId 或 actionType，跳过: action={}", action);
                                continue;
                            }

                            try {
                                AiDecisionActionReq actionReq;
                                if (eventCallback) {
                                    Date scheduleDate = Objects.nonNull(eventDecisionRecord.getScheduleDate())
                                            ? eventDecisionRecord.getScheduleDate()
                                            : DateUtils.truncate(new Date(), Calendar.DATE);
                                    actionReq = AiDecisionActionReq.builder()
                                            .executionId(eventDecisionRecord.getExecutionId())
                                            .actionId(actionId)
                                            .caseId(StringUtils.defaultIfBlank(caseId, eventDecisionRecord.getCaseId()))
                                            .uid(StringUtils.defaultIfBlank(uid, eventDecisionRecord.getUid()))
                                            .actionType(actionType)
                                            .scheduleDate(scheduleDate)
                                            .paramsJson(action.getParams())
                                            .isFallback(NumberUtils.INTEGER_ZERO)
                                            .build();
                                } else {
                                    actionReq = AiDecisionActionReq.builder()
                                            .executionId(currentTimelineBo.getExecutionId())
                                            .actionId(actionId)
                                            .caseId(StringUtils.defaultIfBlank(caseId, currentTimelineBo.getCaseId()))
                                            .uid(StringUtils.defaultIfBlank(uid, currentTimelineBo.getUid()))
                                            .actionType(actionType)
                                            .scheduleDate(currentTimelineBo.getScheduleDate())
                                            .paramsJson(action.getParams())
                                            .isFallback(Objects.nonNull(currentTimelineBo.getIsFallback()) && currentTimelineBo.getIsFallback()
                                                    ? NumberUtils.INTEGER_ONE : NumberUtils.INTEGER_ZERO)
                                            .build();
                                }
                                if (!Boolean.TRUE.equals(switchConfigs.getAiDecisionCallbackExecuteActionSwitch())) {
                                    log.info("小脑回调执行动作开关关闭，跳过执行动作: caseId={}, actionSerial={}, actionId={}, actionType={}",
                                            caseId, actionSerial, actionId, actionType);
                                    continue;
                                }
                                boolean result = aiDecisionActionService.executeAction(actionReq);
                                log.info("执行动作结果: caseId={}, actionId={}, actionType={}, eventCallback={}, result={}",
                                        caseId, actionId, actionType, eventCallback, result);

                            } catch (Exception e) {
                                log.error("执行动作异常: caseId={}, actionId={}, actionType={}",
                                        caseId, actionId, actionType, e);
                            }
                        }
                    }

                    // 4、如果消息的 next_action 字段有值需要把数据落入表 execution_timeline
                    if (nextAction != null) {

                        String plannedTimeStr = nextAction.getPlannedTime();
                        String nextActionType = nextAction.getActionType();

                        if (StringUtils.isNotBlank(plannedTimeStr) && StringUtils.isNotBlank(nextActionType)) {
                            try {
                                Date plannedTime = parseIso8601(plannedTimeStr);
                                Date scheduleDate = DateUtils.truncate(plannedTime, Calendar.DATE);

                                ExecutionTimelineBo timelineBo = new ExecutionTimelineBo();
                                timelineBo.setExecutionId(UUID.randomUUID().toString());
                                timelineBo.setCaseId(caseId);
                                timelineBo.setScheduleDate(scheduleDate);
                                timelineBo.setActionType(nextActionType);
                                timelineBo.setPlannedTime(plannedTime);

                                // 判断 plannedTime 是否在执行窗口（08:00~21:00）内，不在则标记为 SKIPPED
                                Calendar cal = Calendar.getInstance();
                                cal.setTime(plannedTime);
                                int hour = cal.get(Calendar.HOUR_OF_DAY);
                                if (hour < 8 || hour >= 21) {
                                    timelineBo.setStatus(ExecutionTimelineStatus.SKIPPED.getCode());
                                    log.info("计划时间在执行窗口外，标记为 SKIPPED: caseId={}, plannedTime={}", caseId, plannedTime);
                                } else {
                                    timelineBo.setStatus(ExecutionTimelineStatus.PENDING.getCode());
                                }
                                timelineBo.setIsFallback(false);
                                timelineBo.setReasoning(nextAction.getReasoning());
                                //timelineBo.setActionSerial(actionSerial);
                                timelineBo.setTriggerType(TriggerType.ON_TIMER.getCode());
                                timelineBo.setUid(uid);
                                timelineBo.setCreatedBy("KAFKA_CONSUMER");
                                timelineBo.setUpdatedBy("KAFKA_CONSUMER");
                                executionTimelineRepository.insert(timelineBo);
                                log.info("写入 next_action 执行时间线: caseId={}, actionType={}, plannedTime={}",
                                        caseId, nextActionType, plannedTimeStr);
                            } catch (Exception e) {
                                log.error("写入 next_action 执行时间线异常: caseId={}, plannedTime={}",
                                        caseId, plannedTimeStr, e);
                            }
                        } else {
                            log.warn("next_action 缺少 plannedTime 或 actionType，跳过写入: caseId={}", caseId);
                        }
                    }

                    // 5、正常处理完成，按来源更新状态为 DONE
                    if (eventCallback) {
                        eventDecisionRecordRepository.queuedToDone(actionSerial);
                    } else {
                        executionTimelineRepository.queuedToDoneByActionSerial(actionSerial);
                    }

                    return true;
                } catch (Exception e) {
                    log.error("AiDecision consume kafka business error", e);
                    throw new RuntimeException(e);
                }
            });
        } catch (Exception e) {
            log.error("AiDecision consume kafka error", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 解析 ISO8601 格式的时间字符串
     * <p>
     * 支持格式：2026-05-08T14:00:00 或 2026-05-08T14:00:00+08:00
     * </p>
     *
     * @param iso8601Str ISO8601 格式时间字符串
     * @return Date 对象
     * @throws ParseException 解析异常
     */
    private Date parseIso8601(String iso8601Str) throws ParseException {
        // 去掉时区后缀（如 +08:00），按本地时间解析
        String dateStr = iso8601Str;
        int tzIndex = dateStr.indexOf('+');
        if (tzIndex > 0) {
            dateStr = dateStr.substring(0, tzIndex);
        }
        // 兼容带 Z 结尾的 UTC 格式
        if (dateStr.endsWith("Z")) {
            dateStr = dateStr.substring(0, dateStr.length() - 1);
        }
        // 替换 T 为空格，兼容 SimpleDateFormat
        dateStr = dateStr.replace("T", " ");
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(dateStr);
    }
}
