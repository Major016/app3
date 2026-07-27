package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.OutSourceBatchRecordTemp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/15 23:54
 * @Description:
 */
public interface OutSourceBatchRecordTempRepository extends JpaRepository<OutSourceBatchRecordTemp,Long>, QuerydslPredicateExecutor<OutSourceBatchRecordTemp> {

    /**
     * 委外审批成功后，删除委外批次的临时数据
     * @param applyNo  申请号
     */
    @Modifying
    @Transactional(rollbackFor = Exception.class)
    @Query(value = "DELETE FROM plc_out_source_batch_record_temp where apply_no in(?1)",nativeQuery = true)
    void deleteTemDataAfterPass(String applyNo);

    @Modifying
    @Transactional(rollbackFor = Exception.class)
    @Query(value = "update plc_out_source_batch_record_temp set status =?1 where apply_no in(?2)",nativeQuery = true)
    void updatedTemApplyStatus(String status,String applyNo);
}
