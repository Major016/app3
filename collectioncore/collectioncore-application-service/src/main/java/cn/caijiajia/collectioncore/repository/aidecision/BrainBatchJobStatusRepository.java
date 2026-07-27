package cn.caijiajia.collectioncore.repository.aidecision;

import cn.caijiajia.collectioncore.config.structmap.aidecision.BrainBatchJobStatusStructMapper;
import cn.caijiajia.collectioncore.domain.bo.aidecision.BrainBatchJobStatusBo;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aidecision.BrainBatchJobStatusMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.BrainBatchJobStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 大脑批次 Job 执行状态 Repository
 *
 * @author claude
 * @date 2026/05/24
 */
@Slf4j
@Repository
public class BrainBatchJobStatusRepository {

    @Autowired
    private BrainBatchJobStatusMapper brainBatchJobStatusMapper;

    @Autowired
    private BrainBatchJobStatusStructMapper brainBatchJobStatusStructMapper;

    public BrainBatchJobStatusBo findByJobTypeAndBatchNoAndJobDate(String jobType, String batchNo, Date jobDate) {
        List<BrainBatchJobStatus> pojoList = brainBatchJobStatusMapper.selectParentsByJobTypeAndBatchNoAndJobDate(
                jobType, batchNo, jobDate);
        if (pojoList == null || pojoList.isEmpty()) {
            return null;
        }
        if (pojoList.size() > 1) {
            log.error("大脑批次 Job parent 数据异常，同一类型批次日期存在多条 parent: jobType={}, batchNo={}, jobDate={}, count={}",
                    jobType, batchNo, jobDate, pojoList.size());
        }
        return brainBatchJobStatusStructMapper.toBo(pojoList.get(0));
    }

    public BrainBatchJobStatusBo findByShard(String jobType, String batchNo, Date jobDate, Integer shardingTotal,
                                             Integer shardingItem) {
        BrainBatchJobStatus pojo = brainBatchJobStatusMapper.selectByJobTypeAndBatchNoAndJobDateAndShard(jobType,
                batchNo, jobDate, shardingTotal, shardingItem);
        return brainBatchJobStatusStructMapper.toBo(pojo);
    }

    public List<BrainBatchJobStatusBo> findChildren(String jobType, String batchNo, Date jobDate, Integer shardingTotal,
                                                    String nodeType) {
        List<BrainBatchJobStatus> pojoList = brainBatchJobStatusMapper.selectChildrenByJobTypeAndBatchNoAndJobDate(
                jobType, batchNo, jobDate, shardingTotal, nodeType);
        return brainBatchJobStatusStructMapper.toBoList(pojoList);
    }

    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public int create(BrainBatchJobStatusBo bo) {
        BrainBatchJobStatus pojo = brainBatchJobStatusStructMapper.toPojo(bo);
        return brainBatchJobStatusMapper.insertJobStatus(pojo);
    }

    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public BrainBatchJobStatusBo saveIfAbsent(BrainBatchJobStatusBo bo) {
        BrainBatchJobStatusBo existed = findByShard(bo.getJobType(), bo.getBatchNo(), bo.getJobDate(),
                bo.getShardingTotal(), bo.getShardingItem());
        if (existed != null) {
            return existed;
        }
        create(bo);
        return findByShard(bo.getJobType(), bo.getBatchNo(), bo.getJobDate(), bo.getShardingTotal(),
                bo.getShardingItem());
    }

    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public int updateStatus(Long id, String status) {
        return brainBatchJobStatusMapper.updateStatusById(id, status);
    }

    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public int updateStatistics(Long id, Integer total, Integer succTotal, Integer failedTotal, String status) {
        return brainBatchJobStatusMapper.updateStatisticsById(id, total, succTotal, failedTotal, status);
    }
}
