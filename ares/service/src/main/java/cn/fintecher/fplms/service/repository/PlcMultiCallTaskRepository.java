package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcMultiCallStatus;
import cn.fintecher.fplms.entity.domain.PlcMultiCallTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.util.List;

/**
 * @author kounn
 * @date 2021/9/28
 * @Description
 */
public interface PlcMultiCallTaskRepository extends JpaRepository<PlcMultiCallTask, Long>, QuerydslPredicateExecutor<PlcMultiCallTask> {


    @Query(value = " SELECT * FROM plc_multi_call_task WHERE operator_id = ?1 order by id desc  limit 1", nativeQuery = true)
    PlcMultiCallTask findByOperatorId(Long operatorId);

    @Query(value = " SELECT * FROM plc_multi_call_task WHERE operator_id = ?1  and status!='FAIL'  order by id desc  limit 1", nativeQuery = true)
    PlcMultiCallTask findByOperatorIdNoFail(Long operatorId);

    @Query(value = " SELECT * FROM plc_multi_call_task WHERE business_no = ?1 order by id desc  limit 1", nativeQuery = true)
    PlcMultiCallTask findByBusinessNo(String businessNo);

    @Query(value = " SELECT * FROM plc_multi_call_task WHERE campaign_id = ?1 order by id desc  limit 1", nativeQuery = true)
    PlcMultiCallTask findByCampaignId(String campaignId);

    @Transactional
    @Modifying
    @Query(value = "update   plc_multi_call_task set status=?1  where   business_no =?2 ", nativeQuery = true)
    void updatePlcMultiCallTaskStatus(String status,String campaignId);
}
