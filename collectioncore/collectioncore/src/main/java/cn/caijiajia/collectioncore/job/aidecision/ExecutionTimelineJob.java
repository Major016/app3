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
 * 执行时间线定时触发 Job
 *
 * 功能说明：
 * 定期扫描 execution_timeline 表中状态为 PENDING 且到达计划执行时间的节点，
 * 调用小脑 CerebellumDecisionService.triggerOnTimer 方法触发决策。
 *
 * 处理流程：
 * 1. 按主键 id 分片获取 PENDING 状态且 planned_time <= 当前时间-1分钟 的数据
 * 2. 查询后立即将状态预占更新为 QUEUED，防止其他节点重复触发
 * 3. 遍历调用小脑定时触发接口
 * 4. 调用成功：回写 action_serial
 * 5. 调用失败：更新状态为 ERROR，retry_count + 1
 *
 * 配置说明：
 * 需要在调度系统配置此 Job：
 * - Job 名称：executionTimelineJob（Spring Bean 默认名称）
 * - 执行频率：建议每 1-5 分钟执行一次
 * - 分片数：建议 2-4（按机器数量配置）
 *
 * 注意事项：
 * - 本地 IDE 不支持调度，需部署到 dev/sit 环境测试
 * - 每次扫描限制处理数量，避免一次性处理过多任务
 * - 分片环境下通过分片 + 批量预占保证不重复触发
 *
 * @author pf
 * @date 2026/05/14
 */
@JobInfo
@Slf4j
public class ExecutionTimelineJob extends JobExecutor {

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
        log.info("执行时间线定时触发 Job 分片开始执行，shardingContext={}, externalData={}",
                shardingContext, externalData);

        executeCompensation(shardingContext, externalData);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 执行补偿任务（核心逻辑）
     * <p>
     * 处理流程：
     * 1、根据 execution_timeline 的表主键 id 进行分片获取 PENDING 状态数据
     * 2、时间窗口：planned_time > 当前时间-1分钟 AND planned_time <= 当前时间
     * 3、分片数据过滤后立刻更新状态为 QUEUED（批量预占，防止重复触发）
     * 4、调用小脑服务 triggerOnTimer
     * 5、调用失败：更新状态为 ERROR，retry_count + 1
     * 6、调用成功：更新 action_serial
     * 7、逾期补偿：扫描 planned_time < 当前时间-逾期阈值 仍为 PENDING 的节点，补充触发
     * </p>
     *
     * @param shardingContext 分片上下文（非分片场景为 null）
     * @param externalData    外部参数
     * @return Job 执行结果
     */
    private JobResult executeCompensation(ShardingContext shardingContext, String externalData) {
        int totalSuccess = 0;
        int totalFail = 0;

        try {
            Date scheduleDate = DateUtils.truncate(new Date(), Calendar.DATE);

            int shardingTotal = (shardingContext != null) ? shardingContext.getShardingTotal() : 1;
            int shardingItem = (shardingContext != null) ? shardingContext.getShardingItem() : 0;

            // ==================== 主流程：处理当前1分钟窗口内的 PENDING 节点 ====================

            // 时间窗口：planned_time > 当前时间-1分钟 AND planned_time <= 当前时间
            // 假设当前时间 2026-05-08T14:10:00，则查询条件为：
            // planned_time > "2026-05-08T14:09:00" AND planned_time <= "2026-05-08T14:10:00"
            Date maxPlannedTime = new Date();
            Calendar cal = Calendar.getInstance();
            cal.setTime(maxPlannedTime);
            cal.add(Calendar.MINUTE, -1);
            Date minPlannedTime = cal.getTime();

            List<ExecutionTimelineBo> pendingNodes = executionTimelineRepository.findPendingByShard(
                    scheduleDate,
                    minPlannedTime,
                    maxPlannedTime,
                    shardingTotal,
                    shardingItem,
                    configs.getExecutionTimelineBatchLimit()
            );

            if (CollectionUtils.isNotEmpty(pendingNodes)) {
                log.info("执行时间线定时触发 Job 查询到 {} 条待触发节点", pendingNodes.size());
                int[] result = processPendingNodes(pendingNodes);
                totalSuccess += result[0];
                totalFail += result[1];
            } else {
                log.info("执行时间线定时触发 Job 无待触发节点，跳过");
            }

            // ==================== 逾期补偿：处理因 Job 缺席等原因漏掉的 PENDING 节点 ====================
            /*
            * 举例：当前时间 14:10:00，逾期阈值 5 分钟
            * 主流程窗口：planned_time > 14:09:00 AND <= 14:10:00
            * 逾期补偿：planned_time < 14:05:00 AND status='PENDING'
            */

            // 逾期阈值：planned_time < 当前时间-逾期阈值分钟 仍为 PENDING 的节点视为逾期
            int overdueMinutes = configs.getExecutionTimelineOverdueMinutes();
            Calendar overdueCal = Calendar.getInstance();
            overdueCal.add(Calendar.MINUTE, -overdueMinutes);
            Date overdueBeforeTime = overdueCal.getTime();

            List<ExecutionTimelineBo> overdueNodes = executionTimelineRepository.findOverduePendingByShard(
                    scheduleDate,
                    overdueBeforeTime,
                    shardingTotal,
                    shardingItem,
                    configs.getExecutionTimelineBatchLimit()
            );

            if (CollectionUtils.isNotEmpty(overdueNodes)) {
                log.info("执行时间线定时触发 Job 查询到 {} 条逾期 PENDING 节点，开始补偿", overdueNodes.size());
                int[] overdueResult = processPendingNodes(overdueNodes);
                totalSuccess += overdueResult[0];
                totalFail += overdueResult[1];
            }

            log.info("执行时间线定时触发 Job 执行完成，成功={}, 失败={}", totalSuccess, totalFail);
            return new JobResult(JobCodeMessages.SUCCESS_CODE,
                    String.format("执行完成，成功=%d，失败=%d", totalSuccess, totalFail));

        } catch (Exception e) {
            log.error("执行时间线定时触发 Job 执行异常", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE,
                    "执行失败：" + e.getMessage());
        }
    }

    /**
     * 处理 PENDING 节点列表：批量预占 → 逐个触发小脑 → 更新状态
     *
     * @param pendingNodes 待触发的 PENDING 节点列表
     * @return int[2]，[0]=成功数，[1]=失败数
     */
    private int[] processPendingNodes(List<ExecutionTimelineBo> pendingNodes) {
        int successCount = 0;
        int failCount = 0;

        // 批量预占：将 PENDING 状态更新为 QUEUED，防止重复触发
        List<Long> pendingIds = pendingNodes.stream()
                .map(ExecutionTimelineBo::getId)
                .collect(Collectors.toList());
        int batchUpdated = executionTimelineRepository.batchPendingToQueued(pendingIds);
        log.info("批量预占 PENDING→QUEUED: 请求={}, 实际={}", pendingIds.size(), batchUpdated);

        // 遍历调用小脑定时触发方法
        for (ExecutionTimelineBo node : pendingNodes) {
            try {
                CerebellumDecisionService.CerebellumAckResponse ackResponse =
                        cerebellumDecisionService.triggerOnTimer(node.getCaseId(), node.getUid());

                if (ackResponse != null && ackResponse.getActionSerial() != null) {
                    // 调用成功：更新 action_serial 和实际触发时间
                    executionTimelineRepository.updateActionSerial(
                            node.getExecutionId(), ackResponse.getActionSerial(), new Date());
                    successCount++;
                    log.info("定时触发成功: caseId={}, executionId={}, actionSerial={}",
                            node.getCaseId(), node.getExecutionId(), ackResponse.getActionSerial());
                } else {
                    // 调用失败（返回为空或无 actionSerial）：更新状态为 ERROR，retry_count + 1，同时更新实际触发时间
                    executionTimelineRepository.updateToError(node.getExecutionId(), new Date());
                    failCount++;
                    log.error("定时触发失败（响应为空）: caseId={}, executionId={}",
                            node.getCaseId(), node.getExecutionId());
                }
            } catch (Exception e) {
                // 调用异常：更新状态为 ERROR，retry_count + 1，同时更新实际触发时间
                executionTimelineRepository.updateToError(node.getExecutionId(), new Date());
                failCount++;
                log.error("定时触发异常: caseId={}, executionId={}",
                        node.getCaseId(), node.getExecutionId(), e);
            }
        }

        return new int[]{successCount, failCount};
    }
}
