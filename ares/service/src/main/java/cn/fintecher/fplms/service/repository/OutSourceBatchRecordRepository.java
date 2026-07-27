package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.OutSourceBatchRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/15 23:54
 * @Description:
 */
public interface OutSourceBatchRecordRepository extends JpaRepository<OutSourceBatchRecord,Long>, QuerydslPredicateExecutor<OutSourceBatchRecord> {
    List<OutSourceBatchRecord> findByApplyNo(String applyNo);

    @Transactional
    @Modifying
    @Query(value = "UPDATE plc_out_source_batch_record set file_status =?3,fail_reason =?4,file_created_at=?2,updated_at =now() where batch_no =?1  ", nativeQuery = true)
    void updateByBatchNo(String batchNo, Date fileTime, String status, String failReason);

    OutSourceBatchRecord findByBatchNo(String batchNo);
}
