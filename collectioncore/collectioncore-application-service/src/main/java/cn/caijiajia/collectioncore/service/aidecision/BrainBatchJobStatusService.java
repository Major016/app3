package cn.caijiajia.collectioncore.service.aidecision;

import cn.caijiajia.collectioncore.domain.bo.aidecision.BrainBatchJobStatusBo;
import cn.caijiajia.collectioncore.domain.constants.DistributedConstants;
import cn.caijiajia.collectioncore.domain.enums.aidecision.BrainBatchJobStatusEnum;
import cn.caijiajia.collectioncore.repository.aidecision.BrainBatchJobStatusRepository;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 大脑批次 Job 执行状态服务
 *
 * @author claude
 * @date 2026/05/24
 */
@Slf4j
@Service
public class BrainBatchJobStatusService {

    private static final String NODE_TYPE_PARENT = "PARENT";
    private static final String NODE_TYPE_CHILD = "CHILD";
    private static final int PARENT_SHARDING_ITEM = -1;

    @Autowired
    private BrainBatchJobStatusRepository brainBatchJobStatusRepository;

    @Autowired
    private DistributedLock distributedLock;

    /**
     * 获取或创建非分片父任务状态，兼容单分片任务按父任务维度记录执行状态。
     *
     * @param jobType 任务类型
     * @param batchNo 批次号
     * @param jobDate 任务日期
     * @return 批次父任务状态
     */
    public BrainBatchJobStatusBo getOrCreate(String jobType, String batchNo, Date jobDate) {
        return getOrCreateParent(jobType, batchNo, jobDate, 1);
    }

    /**
     * 查询指定批次的父任务状态，用于下游任务判断前置批次是否整体完成。
     *
     * @param jobType 任务类型
     * @param batchNo 批次号
     * @param jobDate 任务日期
     * @return 批次父任务状态，未创建时返回 null
     */
    public BrainBatchJobStatusBo findParent(String jobType, String batchNo, Date jobDate) {
        Date truncatedJobDate = DateUtils.truncate(jobDate, Calendar.DATE);
        BrainBatchJobStatusBo parent = brainBatchJobStatusRepository.findByJobTypeAndBatchNoAndJobDate(jobType,
                batchNo, truncatedJobDate);
        log.info("查询大脑批次 Job parent 状态: jobType={}, batchNo={}, jobDate={}, existed={}", jobType, batchNo,
                truncatedJobDate, parent != null);
        return parent;
    }

    /**
     * 获取或创建分片父任务状态，已存在时复用库中记录，避免调度分片数变更导致重复父任务。
     *
     * @param jobType 任务类型
     * @param batchNo 批次号
     * @param jobDate 任务日期
     * @param shardingTotal 当前调度分片总数
     * @return 批次父任务状态
     */
    public BrainBatchJobStatusBo getOrCreateParent(String jobType, String batchNo, Date jobDate, int shardingTotal) {
        Date truncatedJobDate = DateUtils.truncate(jobDate, Calendar.DATE);
        BrainBatchJobStatusBo existed = brainBatchJobStatusRepository.findByJobTypeAndBatchNoAndJobDate(jobType,
                batchNo, truncatedJobDate);
        if (existed != null) {
            if (existed.getShardingTotal() != null && existed.getShardingTotal() != shardingTotal) {
                log.warn("大脑批次 Job parent 已存在但分片总数不一致，复用库中 parent: jobType={}, batchNo={}, jobDate={}, existedShardTotal={}, currentShardTotal={}",
                        jobType, batchNo, truncatedJobDate, existed.getShardingTotal(), shardingTotal);
            }
            log.info("大脑批次 Job parent 已存在: id={}, jobType={}, batchNo={}, status={}, shardTotal={}",
                    existed.getId(), jobType, batchNo, existed.getStatus(), existed.getShardingTotal());
            return existed;
        }
        return getOrCreateNode(jobType, batchNo, truncatedJobDate, NODE_TYPE_PARENT, shardingTotal,
                PARENT_SHARDING_ITEM);
    }

    /**
     * 获取或创建指定分片的子任务状态，用于记录单个 SchedulerPlus 分片的执行进度。
     *
     * @param jobType 任务类型
     * @param batchNo 批次号
     * @param jobDate 任务日期
     * @param shardingTotal 分片总数
     * @param shardingItem 分片序号
     * @return 分片子任务状态
     */
    public BrainBatchJobStatusBo getOrCreateChild(String jobType, String batchNo, Date jobDate, int shardingTotal,
                                                  int shardingItem) {
        return getOrCreateNode(jobType, batchNo, jobDate, NODE_TYPE_CHILD, shardingTotal, shardingItem);
    }

    private BrainBatchJobStatusBo getOrCreateNode(String jobType, String batchNo, Date jobDate, String nodeType,
                                                  int shardingTotal, int shardingItem) {
        Date truncatedJobDate = DateUtils.truncate(jobDate, Calendar.DATE);
        log.info("获取或创建大脑批次 Job 状态: jobType={}, batchNo={}, jobDate={}, nodeType={}, shard={}/{}",
                jobType, batchNo, truncatedJobDate, nodeType, shardingItem, shardingTotal);
        BrainBatchJobStatusBo existed = brainBatchJobStatusRepository.findByShard(jobType, batchNo, truncatedJobDate,
                shardingTotal, shardingItem);
        if (existed != null) {
            log.info("大脑批次 Job 状态已存在: id={}, jobType={}, batchNo={}, status={}, nodeType={}, shard={}/{}",
                    existed.getId(), jobType, batchNo, existed.getStatus(), nodeType, shardingItem, shardingTotal);
            return existed;
        }

        BrainBatchJobStatusBo created = new BrainBatchJobStatusBo();
        created.setJobType(jobType);
        created.setStatus(BrainBatchJobStatusEnum.CREATED.getCode());
        created.setBatchNo(batchNo);
        created.setJobDate(truncatedJobDate);
        created.setNodeType(nodeType);
        created.setShardingTotal(shardingTotal);
        created.setShardingItem(shardingItem);
        created.setTotal(0);
        created.setSuccTotal(0);
        created.setFailedTotal(0);
        BrainBatchJobStatusBo saved = brainBatchJobStatusRepository.saveIfAbsent(created);
        log.info("大脑批次 Job 状态创建完成: id={}, jobType={}, batchNo={}, status={}, nodeType={}, shard={}/{}",
                saved == null ? null : saved.getId(), jobType, batchNo, saved == null ? null : saved.getStatus(),
                nodeType, shardingItem, shardingTotal);
        return saved;
    }

    /**
     * 将任务状态切换为 RUNNING，仅允许 CREATED 或 PAUSED 状态进入执行态。
     *
     * @param statusBo 批次任务状态
     * @return 更新后的批次任务状态
     */
    public BrainBatchJobStatusBo startRunning(BrainBatchJobStatusBo statusBo) {
        if (statusBo == null || statusBo.getId() == null) {
            log.warn("大脑批次 Job 状态为空，无法切换为 RUNNING: statusNull={}", statusBo == null);
            return statusBo;
        }
        if (BrainBatchJobStatusEnum.DONE.getCode().equals(statusBo.getStatus())) {
            log.info("大脑批次 Job 已完成，跳过 RUNNING 状态切换: id={}, jobType={}, batchNo={}, nodeType={}, shard={}",
                    statusBo.getId(), statusBo.getJobType(), statusBo.getBatchNo(), statusBo.getNodeType(),
                    statusBo.getShardingItem());
            return statusBo;
        }
        if (BrainBatchJobStatusEnum.CREATED.getCode().equals(statusBo.getStatus())
                || BrainBatchJobStatusEnum.PAUSED.getCode().equals(statusBo.getStatus())) {
            log.info("大脑批次 Job 状态切换为 RUNNING: id={}, jobType={}, batchNo={}, fromStatus={}, nodeType={}, shard={}",
                    statusBo.getId(), statusBo.getJobType(), statusBo.getBatchNo(), statusBo.getStatus(),
                    statusBo.getNodeType(), statusBo.getShardingItem());
            brainBatchJobStatusRepository.updateStatus(statusBo.getId(), BrainBatchJobStatusEnum.RUNNING.getCode());
            statusBo.setStatus(BrainBatchJobStatusEnum.RUNNING.getCode());
        } else {
            log.info("大脑批次 Job 当前状态无需切换为 RUNNING: id={}, jobType={}, batchNo={}, status={}, nodeType={}, shard={}",
                    statusBo.getId(), statusBo.getJobType(), statusBo.getBatchNo(), statusBo.getStatus(),
                    statusBo.getNodeType(), statusBo.getShardingItem());
        }
        return statusBo;
    }

    /**
     * 暂停运行中的任务，保留当前统计数据用于后续恢复或人工排查。
     *
     * @param statusBo 批次任务状态
     * @return 更新后的批次任务状态
     */
    public BrainBatchJobStatusBo pause(BrainBatchJobStatusBo statusBo) {
        if (statusBo == null || statusBo.getId() == null) {
            log.warn("大脑批次 Job 状态为空，无法切换为 PAUSED: statusNull={}", statusBo == null);
            return statusBo;
        }
        if (BrainBatchJobStatusEnum.RUNNING.getCode().equals(statusBo.getStatus())) {
            log.info("大脑批次 Job 状态切换为 PAUSED: id={}, jobType={}, batchNo={}, nodeType={}, shard={}",
                    statusBo.getId(), statusBo.getJobType(), statusBo.getBatchNo(), statusBo.getNodeType(),
                    statusBo.getShardingItem());
            brainBatchJobStatusRepository.updateStatus(statusBo.getId(), BrainBatchJobStatusEnum.PAUSED.getCode());
            statusBo.setStatus(BrainBatchJobStatusEnum.PAUSED.getCode());
        } else {
            log.info("大脑批次 Job 当前状态无需切换为 PAUSED: id={}, jobType={}, batchNo={}, status={}, nodeType={}, shard={}",
                    statusBo.getId(), statusBo.getJobType(), statusBo.getBatchNo(), statusBo.getStatus(),
                    statusBo.getNodeType(), statusBo.getShardingItem());
        }
        return statusBo;
    }

    /**
     * 将任务状态切换为 DONE，并写入本次执行统计数据。
     *
     * @param statusBo 批次任务状态
     * @param total 执行总数
     * @param succTotal 成功总数
     * @param failedTotal 失败总数
     * @return 更新后的批次任务状态
     */
    public BrainBatchJobStatusBo done(BrainBatchJobStatusBo statusBo, int total, int succTotal, int failedTotal) {
        if (statusBo == null || statusBo.getId() == null) {
            log.warn("大脑批次 Job 状态为空，无法切换为 DONE: statusNull={}, total={}, succTotal={}, failedTotal={}",
                    statusBo == null, total, succTotal, failedTotal);
            return statusBo;
        }
        if (failedTotal < 0 || succTotal > total) {
            log.warn("大脑批次 Job 完成统计异常: id={}, jobType={}, batchNo={}, total={}, succTotal={}, failedTotal={}",
                    statusBo.getId(), statusBo.getJobType(), statusBo.getBatchNo(), total, succTotal, failedTotal);
        }
        if (BrainBatchJobStatusEnum.DONE.getCode().equals(statusBo.getStatus())) {
            log.info("大脑批次 Job 已完成，跳过 DONE 状态切换: id={}, jobType={}, batchNo={}, nodeType={}, shard={}",
                    statusBo.getId(), statusBo.getJobType(), statusBo.getBatchNo(), statusBo.getNodeType(),
                    statusBo.getShardingItem());
            return statusBo;
        }
        log.info("大脑批次 Job 状态切换为 DONE: id={}, jobType={}, batchNo={}, nodeType={}, shard={}, total={}, succTotal={}, failedTotal={}",
                statusBo.getId(), statusBo.getJobType(), statusBo.getBatchNo(), statusBo.getNodeType(),
                statusBo.getShardingItem(), total, succTotal, failedTotal);
        brainBatchJobStatusRepository.updateStatistics(statusBo.getId(), total, succTotal, failedTotal,
                BrainBatchJobStatusEnum.DONE.getCode());
        statusBo.setTotal(total);
        statusBo.setSuccTotal(succTotal);
        statusBo.setFailedTotal(failedTotal);
        statusBo.setStatus(BrainBatchJobStatusEnum.DONE.getCode());
        return statusBo;
    }

    /**
     * 完成当前分片子任务并尝试聚合父任务。
     * 使用按 jobType、batchNo、jobDate 区分的分布式锁串行化聚合过程，避免多个分片并发完成时互相看不到
     * 对方的 DONE 状态，导致所有子任务已完成但父任务仍停留在 RUNNING。
     *
     * @param childStatus 当前分片子任务状态
     * @param parentStatus 批次父任务状态
     * @param total 当前分片执行总数
     * @param succTotal 当前分片成功总数
     * @param failedTotal 当前分片失败总数
     * @return 更新后的当前分片子任务状态
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public BrainBatchJobStatusBo doneChildAndTryCompleteParent(BrainBatchJobStatusBo childStatus,
                                                               BrainBatchJobStatusBo parentStatus, int total,
                                                               int succTotal, int failedTotal) {
        log.info("大脑批次 Job 子任务完成并尝试聚合父任务: childId={}, parentId={}, total={}, succTotal={}, failedTotal={}",
                childStatus == null ? null : childStatus.getId(), parentStatus == null ? null : parentStatus.getId(),
                total, succTotal, failedTotal);
        String lockKey = buildParentCompleteLockKey(parentStatus, childStatus);
        distributedLock.lock(lockKey);
        try {
            BrainBatchJobStatusBo doneChild = done(childStatus, total, succTotal, failedTotal);
            if (parentStatus == null || parentStatus.getId() == null) {
                log.warn("大脑批次 Job 父任务为空，无法聚合: childId={}", childStatus == null ? null : childStatus.getId());
                return doneChild;
            }

            int shardingTotal = parentStatus.getShardingTotal() == null ? 1 : parentStatus.getShardingTotal();
            List<BrainBatchJobStatusBo> children = brainBatchJobStatusRepository.findChildren(parentStatus.getJobType(),
                    parentStatus.getBatchNo(), parentStatus.getJobDate(), shardingTotal, NODE_TYPE_CHILD);
            if (CollectionUtils.isEmpty(children) || children.size() < shardingTotal) {
                log.info("大脑批次 Job 子任务尚未全部创建: jobType={}, batchNo={}, childCount={}, shardingTotal={}",
                        parentStatus.getJobType(), parentStatus.getBatchNo(), children == null ? 0 : children.size(),
                        shardingTotal);
                return doneChild;
            }

            int parentTotal = 0;
            int parentSuccTotal = 0;
            int parentFailedTotal = 0;
            for (BrainBatchJobStatusBo child : children) {
                if (!BrainBatchJobStatusEnum.DONE.getCode().equals(child.getStatus())) {
                    log.info("大脑批次 Job 子任务尚未全部完成: jobType={}, batchNo={}, shard={}/{}, status={}",
                            parentStatus.getJobType(), parentStatus.getBatchNo(), child.getShardingItem(), shardingTotal,
                            child.getStatus());
                    return doneChild;
                }
                parentTotal += safeInt(child.getTotal());
                parentSuccTotal += safeInt(child.getSuccTotal());
                parentFailedTotal += safeInt(child.getFailedTotal());
            }

            log.info("大脑批次 Job 所有子任务完成，开始聚合父任务: jobType={}, batchNo={}, shardingTotal={}, total={}, succTotal={}, failedTotal={}",
                    parentStatus.getJobType(), parentStatus.getBatchNo(), shardingTotal, parentTotal, parentSuccTotal,
                    parentFailedTotal);
            done(parentStatus, parentTotal, parentSuccTotal, parentFailedTotal);
            log.info("大脑批次 Job 父任务已完成: jobType={}, batchNo={}, total={}, succTotal={}, failedTotal={}",
                    parentStatus.getJobType(), parentStatus.getBatchNo(), parentTotal, parentSuccTotal, parentFailedTotal);
            return doneChild;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 更新任务统计数据和目标状态，用于非标准状态流转场景复用统一更新逻辑。
     *
     * @param statusBo 批次任务状态
     * @param total 执行总数
     * @param succTotal 成功总数
     * @param failedTotal 失败总数
     * @param status 目标状态
     * @return 更新后的批次任务状态
     */
    public BrainBatchJobStatusBo updateStatistics(BrainBatchJobStatusBo statusBo, int total, int succTotal,
                                                   int failedTotal, String status) {
        if (statusBo == null || statusBo.getId() == null) {
            log.warn("大脑批次 Job 状态为空，无法更新统计: statusNull={}, total={}, succTotal={}, failedTotal={}, targetStatus={}",
                    statusBo == null, total, succTotal, failedTotal, status);
            return statusBo;
        }
        log.info("更新大脑批次 Job 统计: id={}, jobType={}, batchNo={}, total={}, succTotal={}, failedTotal={}, targetStatus={}",
                statusBo.getId(), statusBo.getJobType(), statusBo.getBatchNo(), total, succTotal, failedTotal, status);
        brainBatchJobStatusRepository.updateStatistics(statusBo.getId(), total, succTotal, failedTotal, status);
        statusBo.setTotal(total);
        statusBo.setSuccTotal(succTotal);
        statusBo.setFailedTotal(failedTotal);
        statusBo.setStatus(status);
        return statusBo;
    }

    private String buildParentCompleteLockKey(BrainBatchJobStatusBo parentStatus, BrainBatchJobStatusBo childStatus) {
        BrainBatchJobStatusBo lockSource = parentStatus == null ? childStatus : parentStatus;
        if (lockSource == null) {
            return DistributedConstants.BRAIN_BATCH_JOB_STATUS_LOCK + "UNKNOWN";
        }
        return DistributedConstants.BRAIN_BATCH_JOB_STATUS_LOCK + lockSource.getJobType() + ":" + lockSource.getBatchNo()
                + ":" + formatJobDate(lockSource.getJobDate());
    }

    private String formatJobDate(Date jobDate) {
        if (jobDate == null) {
            return "UNKNOWN";
        }
        return new SimpleDateFormat("yyyyMMdd").format(jobDate);
    }

    private int safeInt(Integer value) {
        return value == null ? 0 : value;
    }
}
