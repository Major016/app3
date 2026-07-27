package cn.caijiajia.collectioncore.job.aidecision;

import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.aidecision.DecisionApiLogBo;
import cn.caijiajia.collectioncore.domain.enums.aidecision.EventType;
import cn.caijiajia.collectioncore.domain.enums.aidecision.TriggerType;
import cn.caijiajia.collectioncore.repository.aidecision.DecisionApiLogRepository;
import cn.caijiajia.collectioncore.service.aidecision.CerebellumDecisionService;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 决策 API Event Error 补偿 Job
 *
 * 功能说明：
 * 定期扫描 decision_api_log 表中 trigger_type=ON_EVENT 且 status=0(失败) 的记录，
 * 对 retry_count 未超过阈值的记录重新调用小脑事件触发决策，
 * 超过阈值的记录标记为 3(取消) 放弃重试。
 *
 * 处理流程：
 * 1. 按主键 id 分片获取 status=0(失败) 且 trigger_type=ON_EVENT 的数据
 * 2. 批量预占更新为 2(补偿中)，防止重复触发
 * 3. 判断 retry_count 是否超过阈值，超过则标记 3(取消)
 * 4. 未超过阈值：从 request_json 解析事件参数，调用小脑 triggerOnEvent
 * 5. 调用失败：更新状态为 0(失败)，retry_count + 1
 * 6. 调用成功：更新状态为 1(成功)
 *
 * 配置说明：
 * - Job 名称：eventErrorJob（Spring Bean 默认名称）
 * - 执行频率：建议每 10-30 分钟执行一次
 * - 分片数：建议 2-4（按机器数量配置）
 * - 重试阈值：通过配置中心 collectioncore_decision_api_retry_limit 控制，默认 3
 *
 * @author pf
 * @date 2026/05/18
 */
@JobInfo
@Slf4j
public class EventErrorJob extends JobExecutor {

    @Autowired
    private DistributedLock distributedLock;

    @Resource(name = "collectioncore")
    private RedisClient redisTemplate;

    @Autowired
    private DecisionApiLogRepository decisionApiLogRepository;

    @Autowired
    private CerebellumDecisionService cerebellumDecisionService;

    @Autowired
    private Configs configs;

    /**
     * 分片执行入口
     *
     * @param shardingContext 分片上下文
     * @param externalData    外部参数
     * @return Job 执行结果
     */
    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        log.info("决策 API Event Error 补偿 Job 分片开始执行，shardingContext={}, externalData={}",
                shardingContext, externalData);

        executeCompensation(shardingContext, externalData);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 执行补偿任务（核心逻辑）
     * <p>
     * 处理流程：
     * 1、根据 decision_api_log 的表主键 id 进行分片获取 status=0(失败) 且 trigger_type=ON_EVENT 的数据
     * 2、分片数据过滤后立刻更新状态为 2(补偿中)（批量预占，防止重复触发）
     * 3、判断 retry_count 是否大于阈值，大于则标记为 3(取消) 处理结束，否则继续向下执行
     * 4、从 request_json 解析事件参数，调用小脑服务 triggerOnEvent
     * 5、调用失败：更新状态为 0(失败)，retry_count + 1
     * 6、调用成功：更新状态为 1(成功)
     * </p>
     *
     * @param shardingContext 分片上下文（非分片场景为 null）
     * @param externalData    外部参数
     * @return Job 执行结果
     */
    private JobResult executeCompensation(ShardingContext shardingContext, String externalData) {
        int successCount = 0;
        int failCount = 0;
        int cancelCount = 0;

        try {
            // 1、按主键 id 分片获取 status=0(失败) 且 trigger_type=ON_EVENT 的数据
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            Date startTime = cal.getTime();
            Date endTime = new Date();

            int shardingTotal = (shardingContext != null) ? shardingContext.getShardingTotal() : 1;
            int shardingItem = (shardingContext != null) ? shardingContext.getShardingItem() : 0;

            List<DecisionApiLogBo> eventFailedLogs = decisionApiLogRepository.findFailedByShard(
                    startTime,
                    endTime,
                    TriggerType.ON_EVENT.getCode(),
                    shardingTotal,
                    shardingItem,
                    configs.getDecisionApiErrorBatchLimit()
            );

            if (CollectionUtils.isEmpty(eventFailedLogs)) {
                log.info("决策 API Event Error 补偿 Job 无 ON_EVENT 失败记录，跳过");
                return new JobResult(JobCodeMessages.SUCCESS_CODE, "无 ON_EVENT 失败记录");
            }

            log.info("决策 API Event Error 补偿 Job 查询到 {} 条 ON_EVENT 失败记录", eventFailedLogs.size());

            // 2、批量预占：将 status=0(失败) 更新为 2(补偿中)，防止重复触发
            List<Long> failedIds = eventFailedLogs.stream()
                    .map(DecisionApiLogBo::getId)
                    .collect(Collectors.toList());
            int batchUpdated = decisionApiLogRepository.batchFailedToCompensate(failedIds);
            log.info("批量预占 FAILED→COMPENSATE: 请求={}, 实际={}", failedIds.size(), batchUpdated);

            int retryLimit = configs.getDecisionApiRetryLimit();

            for (DecisionApiLogBo logBo : eventFailedLogs) {
                try {
                    // 3、判断 retry_count 是否超过阈值
                    if (logBo.getRetryCount() != null && logBo.getRetryCount() >= retryLimit) {
                        decisionApiLogRepository.updateToCancelled(logBo.getId());
                        cancelCount++;
                        log.warn("重试次数超过阈值，标记为 CANCELLED: id={}, caseId={}, retryCount={}, limit={}",
                                logBo.getId(), logBo.getCaseId(), logBo.getRetryCount(), retryLimit);
                        continue;
                    }

                    // 4、从 request_json 解析事件参数，调用小脑 triggerOnEvent
                    CerebellumDecisionService.CerebellumAckResponse ackResponse = retryTriggerOnEvent(logBo);

                    if (ackResponse != null && ackResponse.getActionSerial() != null) {
                        // 6、调用成功：更新状态为 1(成功)
                        decisionApiLogRepository.updateToSuccess(
                                logBo.getId(),
                                null,
                                null,
                                ackResponse.getActionSerial()
                        );
                        successCount++;
                        log.info("Event Error 补偿触发成功: id={}, caseId={}, actionSerial={}",
                                logBo.getId(), logBo.getCaseId(), ackResponse.getActionSerial());
                    } else {
                        // 5、调用失败：更新状态为 0(失败)，retry_count + 1
                        decisionApiLogRepository.updateRetryFailed(logBo.getId());
                        failCount++;
                        log.error("Event Error 补偿触发失败（响应为空）: id={}, caseId={}",
                                logBo.getId(), logBo.getCaseId());
                    }
                } catch (Exception e) {
                    // 5、调用异常：更新状态为 0(失败)，retry_count + 1
                    decisionApiLogRepository.updateRetryFailed(logBo.getId());
                    failCount++;
                    log.error("Event Error 补偿触发异常: id={}, caseId={}",
                            logBo.getId(), logBo.getCaseId(), e);
                }
            }

            log.info("决策 API Event Error 补偿 Job 执行完成，成功={}, 失败={}, 取消={}", successCount, failCount, cancelCount);
            return new JobResult(JobCodeMessages.SUCCESS_CODE,
                    String.format("执行完成，成功=%d，失败=%d，取消=%d", successCount, failCount, cancelCount));

        } catch (Exception e) {
            log.error("决策 API Event Error 补偿 Job 执行异常", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE,
                    "执行失败：" + e.getMessage());
        }
    }

    /**
     * 从 request_json 中解析事件参数，重新调用 triggerOnEvent
     *
     * @param logBo 失败的决策日志
     * @return 小脑同步响应
     */
    private CerebellumDecisionService.CerebellumAckResponse retryTriggerOnEvent(DecisionApiLogBo logBo) {
        String caseId = logBo.getCaseId();
        String requestJson = logBo.getRequestJson();

        if (StringUtils.isBlank(requestJson)) {
            log.warn("request_json 为空，无法重试 ON_EVENT: id={}, caseId={}", logBo.getId(), caseId);
            return null;
        }

        try {
            JSONObject requestObj = JSON.parseObject(requestJson);
            JSONObject eventObj = requestObj.getJSONObject("event");
            if (eventObj == null) {
                log.warn("request_json 中无 event 字段，无法重试 ON_EVENT: id={}, caseId={}", logBo.getId(), caseId);
                return null;
            }

            String type = eventObj.getString("type");
            String actionId = eventObj.getString("action_id");
            String resultCode = eventObj.getString("result_code");
            Object detail = eventObj.get("detail");
            String occurredAt = eventObj.getString("occurred_at");

            // 解析 uid
            String uid = requestObj.getString("uid");

            // 解析事件类型
            EventType eventType = parseEventType(type);
            if (eventType == null) {
                log.warn("无法识别的事件类型: type={}, id={}, caseId={}", type, logBo.getId(), caseId);
                return null;
            }

            return cerebellumDecisionService.triggerOnEvent(
                    caseId, uid, eventType, actionId, resultCode, detail, occurredAt);
        } catch (Exception e) {
            log.error("解析 request_json 失败，无法重试 ON_EVENT: id={}, caseId={}", logBo.getId(), caseId, e);
            return null;
        }
    }

    /**
     * 解析事件类型枚举
     *
     * @param code 事件类型编码
     * @return EventType 枚举值，无法识别返回 null
     */
    private EventType parseEventType(String code) {
        if (StringUtils.isBlank(code)) {
            return null;
        }
        for (EventType type : EventType.values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
