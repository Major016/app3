package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseFollowupRecordRepair;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.Date;

public interface CaseFollowupRecordRepairRepository extends JpaRepository<CaseFollowupRecordRepair,Long>, QuerydslPredicateExecutor<CaseFollowupRecordRepair> {

    @Query(value = " SELECT * FROM plc_case_followup_record_repair WHERE call_id = ?1 and status = 0", nativeQuery = true)
    CaseFollowupRecordRepair findByCallIdAndStatus(String callId);

    CaseFollowupRecordRepair findByCallId(String callId);

    /**
     * 根据callId查询
     * @param callId callId
     * @return CaseFollowupRecordRepair
     */
    @Query(value = " SELECT * FROM plc_case_followup_record_repair WHERE call_id = ?1 and end_time >= ?2 and end_time <= ?3 limit 1", nativeQuery = true)
    CaseFollowupRecordRepair findByCallIdAndEndTimeWithOne(String callId, Date startTime, Date endTime);

}
