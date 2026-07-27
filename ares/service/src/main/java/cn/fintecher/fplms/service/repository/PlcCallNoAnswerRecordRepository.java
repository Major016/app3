package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcCallNoAnswerRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * @Author feiyang.duan
 * @Date 2021年09月22日15:26:10
 * 电话未接听记录
 */
@Repository
public interface PlcCallNoAnswerRecordRepository extends JpaRepository<PlcCallNoAnswerRecord, Long>, QuerydslPredicateExecutor<PlcCallNoAnswerRecord> {

    @Query(value ="select * from plc_call_no_answer_record where ani = ?1 and case_number=?2 order by created_at desc limit 1", nativeQuery = true)
    Optional<PlcCallNoAnswerRecord> selectByAniAndCaseNumber(String ani, String caseNumber);

    Optional<PlcCallNoAnswerRecord> findPlcCallNoAnswerRecordByCallIdEquals(String callId);

    List<PlcCallNoAnswerRecord> findByCallIdIn(List<String> callIdList);
}
