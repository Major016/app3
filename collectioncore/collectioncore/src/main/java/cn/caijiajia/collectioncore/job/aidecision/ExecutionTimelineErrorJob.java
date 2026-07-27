package cn.caijiajia.collectioncore.job.aidecision;

import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.aidecision.ExecutionTimelineBo;
import cn.caijiajia.collectioncore.repository.aidecision.ExecutionTimelineRepository;
import cn.caijiajia.collectioncore.service.aidecision.CerebellumDecisionService;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.schedulerplus.client.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 执行时间线 Error 补偿 Job
 *
 * 功能说明：
 * 定期扫描 execution_timeline 表中状态为 ERROR 的节点，
 * 对 retry_count 未超过阈值的节点重新调用小脑触发决策，
 * 超过阈值的节点标记为 CANCELLED 放弃重试。
 *
 * 处理流程：
 * 1. 按主键 id 分片获取 ERROR 状态的数据
 * 2. 批量预占更新为 QUEUED，防止重复触发
 * 3. 判断 retry_count 是否超过阈值，超过则标记 CANCELLED
 * 4. 未超过阈值：调用小脑 triggerOnTimer
 * 5. 调用失败：更新状态为 ERROR，retry_count + 1
 * 6. 调用成功：更新 action_serial
 *
 * 配置说明：
 * - Job 名称：executionTimelineErrorJob（Spring Bean 默认名称）
 * - 执行频率：建议每 10-30 分钟执行一次
 * - 分片数：建议 2-4（按机器数量配置）
 * - 重试阈值：通过配置中心 collectioncore_execution_timeline_retry_limit 控制，默认 3
 *
 * @author pf
 * @date 2026/05/14
 */
@JobInfo
@Slf4j
public class ExecutionTimelineErrorJob extends JobExecutor {

    @Autowired
    private DistributedLock distributedLock;

    @Resource(name = "collectioncore")
    private RedisClient redisTemplate;

    @Autowired
    private ExecutionTimelineRepository executionTimelineRepository;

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
        log.info("执行时间线 Error 补偿 Job 分片开始执行，shardingContext={}, externalData={}",
                shardingContext, externalData);

        executeCompensation(shardingContext, externalData);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 执行补偿任务（核心逻辑）
     * <p>
     * 处理流程：
     * 1、根据 execution_timeline 的表主键 id 进行分片获取 ERROR 状态数据
     * 2、分片数据过滤后立刻更新状态为 QUEUED（批量预占，防止重复触发）
     * 3、判断 retry_count 是否大于阈值，大于则标记为 CANCELLED 处理结束，否则继续向下执行
     * 4、调用小脑服务 triggerOnTimer
     * 5、调用失败：更新状态为 ERROR，retry_count + 1
     * 6、调用成功：更新 action_serial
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
            // 1、根据主键 id 分片获取 ERROR 状态的数据
            Date scheduleDate = DateUtils.truncate(new Date(), Calendar.DATE);

            int shardingTotal = (shardingContext != null) ? shardingContext.getShardingTotal() : 1;
            int shardingItem = (shardingContext != null) ? shardingContext.getShardingItem() : 0;

            List<ExecutionTimelineBo> errorNodes = executionTimelineRepository.findErrorByShard(
                    scheduleDate,
                    shardingTotal,
                    shardingItem,
                    configs.getExecutionTimelineBatchLimit()
            );

            if (CollectionUtils.isEmpty(errorNodes)) {
                log.info("执行时间线 Error 补偿 Job 无 ERROR 节点，跳过");
                return new JobResult(JobCodeMessages.SUCCESS_CODE, "无 ERROR 节点");
            }

            log.info("执行时间线 Error 补偿 Job 查询到 {} 条 ERROR 节点", errorNodes.size());

            // 2、批量预占：将 ERROR 状态更新为 QUEUED，防止重复触发
            List<Long> errorIds = errorNodes.stream()
                    .map(ExecutionTimelineBo::getId)
                    .collect(Collectors.toList());
            int batchUpdated = executionTimelineRepository.batchErrorToQueued(errorIds);
            log.info("批量预占 ERROR→QUEUED: 请求={}, 实际={}", errorIds.size(), batchUpdated);

            int retryLimit = configs.getExecutionTimelineRetryLimit();

            for (ExecutionTimelineBo node : errorNodes) {
                try {
                    // 3、判断 retry_count 是否超过阈值
                    if (node.getRetryCount() != null && node.getRetryCount() >= retryLimit) {
                        executionTimelineRepository.updateToCancelled(node.getExecutionId());
                        cancelCount++;
                        log.warn("重试次数超过阈值，标记为 CANCELLED: caseId={}, executionId={}, retryCount={}, limit={}",
                                node.getCaseId(), node.getExecutionId(), node.getRetryCount(), retryLimit);
                        continue;
                    }

                    // 4、调用小脑定时触发方法
                    CerebellumDecisionService.CerebellumAckResponse ackResponse =
                            cerebellumDecisionService.triggerOnTimer(node.getCaseId(), node.getUid());

                    if (ackResponse != null && ackResponse.getActionSerial() != null) {
                        // 6、调用成功：更新 action_serial 和实际触发时间
                        executionTimelineRepository.updateActionSerial(
                                node.getExecutionId(), ackResponse.getActionSerial(), new Date());
                        successCount++;
                        log.info("Error 补偿触发成功: caseId={}, executionId={}, actionSerial={}",
                                node.getCaseId(), node.getExecutionId(), ackResponse.getActionSerial());
                    } else {
                        // 5、调用失败（返回为空或无 actionSerial）：更新状态为 ERROR，retry_count + 1，同时更新实际触发时间
                        executionTimelineRepository.updateToError(node.getExecutionId(), new Date());
                        failCount++;
                        log.error("Error 补偿触发失败（响应为空）: caseId={}, executionId={}",
                                node.getCaseId(), node.getExecutionId());
                    }
                } catch (Exception e) {
                    // 5、调用异常：更新状态为 ERROR，retry_count + 1，同时更新实际触发时间
                    executionTimelineRepository.updateToError(node.getExecutionId(), new Date());
                    failCount++;
                    log.error("Error 补偿触发异常: caseId={}, executionId={}",
                            node.getCaseId(), node.getExecutionId(), e);
                }
            }

            log.info("执行时间线 Error 补偿 Job 执行完成，成功={}, 失败={}, 取消={}", successCount, failCount, cancelCount);
            return new JobResult(JobCodeMessages.SUCCESS_CODE,
                    String.format("执行完成，成功=%d，失败=%d，取消=%d", successCount, failCount, cancelCount));

        } catch (Exception e) {
            log.error("执行时间线 Error 补偿 Job 执行异常", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE,
                    "执行失败：" + e.getMessage());
        }
    }
}
