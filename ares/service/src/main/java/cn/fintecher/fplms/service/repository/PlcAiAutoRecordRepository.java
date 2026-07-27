package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcAiAutoRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.util.Optional;


/**
 * PlcAiAutoRecordRepository
 */
public interface PlcAiAutoRecordRepository extends JpaRepository<PlcAiAutoRecord,Long>, QuerydslPredicateExecutor<PlcAiAutoRecord> {

    /**
     * 根据callId查询
     *
     * @param callId callId
     * @return PlcAiAutoRecord
     */
    @Query(value ="select * from plc_ai_auto_record where call_id = ?1 limit 1", nativeQuery = true)
    PlcAiAutoRecord selectByCallId(String callId);

    /**
     * Update case number by call id.
     *
     * @param caseNumber the case number
     * @param callId     the call id
     */
    @Transactional
    @Modifying
    @Query(value = "UPDATE plc_ai_auto_record set case_number = ?1  WHERE call_id =?2 ", nativeQuery = true)
    void updateCaseNumberByCallId(String caseNumber, String callId);
}
