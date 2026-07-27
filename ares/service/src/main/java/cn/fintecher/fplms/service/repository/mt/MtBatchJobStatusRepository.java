package cn.fintecher.fplms.service.repository.mt;

import cn.fintecher.fplms.entity.middletable.MtBatchJobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;

/**
 * @Author: hankins
 * @Date: 2021-05-26 11:51
 * @Description:
 */
public interface MtBatchJobStatusRepository extends JpaRepository<MtBatchJobStatus, Long>, QuerydslPredicateExecutor<MtBatchJobStatus> {
    /**
     * 更新中间表状态为结束
     */
    @Transactional
    @Modifying
    @Query(value = "UPDATE mt_batch_job_status set status ='OVER'  where batch_no =?1 and job_type =?2 ", nativeQuery = true)
    void updateOver(String batchNo, String caseResultInfoJob);

    /**
     * 更新中间表状态为结束
     */
    @Transactional
    @Modifying
    @Query(value = "UPDATE mt_batch_job_status set status ='DONE'  where batch_no =?1 ", nativeQuery = true)
    void updateDone(String batchNo);

}
