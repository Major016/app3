package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseFollowupRecord;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.Date;
import java.util.List;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 17:54 2020/12/18
 */
public interface CaseFollowupRecordRepository extends JpaRepository<CaseFollowupRecord,Long>, QuerydslPredicateExecutor<CaseFollowupRecord> {
    @Query(value = "SELECT r.case_number caseNumber,concat_ws('|',case when r.phone_code='' then null else r.phone_code end,case when r.follow_content='' then null else r.follow_content end) remark,r.operator_id operatorId,r.operator_real_name operatorRealName, " +
            "c.action_code actionCode,c.priority priority,r.created_at createdAt,c.action_code_paraphrase actionCodeParaphrase from plc_case_followup_record r " +
            "LEFT JOIN plc_phone_code c on r.phone_code=c.telephone_code " +
            "where r.case_number=?1 and TO_DAYS(r.created_at) = TO_DAYS(NOW()) and r.phone_code is not null " +
            "ORDER BY c.priority ASC,r.created_at DESC limit 1 ", nativeQuery = true)
    List<Object[]> queryTopOne(String caseNumber);

    @Query(value = "SELECT r.case_number from plc_case_followup_record r where r.created_at >= ?1 and r.created_at <= ?2 GROUP BY case_number ", nativeQuery = true)
    List<String> findCaseNumber(String startTime, String endTime);

    @Query(value = " SELECT * FROM plc_case_followup_record WHERE case_number = ?1 order by id desc ", nativeQuery = true)
    List<CaseFollowupRecord> findByCaseNumber(String caseNumber);

    @Query(value = " SELECT * FROM plc_case_followup_record WHERE phone_code IS NOT NULL AND case_number = ?1 ORDER BY id DESC limit 1 ", nativeQuery = true)
    CaseFollowupRecord findFirstPhoneCode(String caseNumber);

    List<CaseFollowupRecord> findByCallIdIn(List<String> callIdList);

    CaseFollowupRecord findFirstByCaseNumberAndTargetPhoneAndCreatedAtGreaterThanEqualOrderByUpdatedAtDesc(String caseNumber,String phone, Date date);

    CaseFollowupRecord findFirstByCaseNumberAndCallId(String caseNumber,String callId);

    /**
     * 保存
     *
     * @param s
     * @return
     */
    @Override
    CaseFollowupRecord save(CaseFollowupRecord s);


    @Query(value = " SELECT * FROM plc_case_followup_record WHERE call_id = ?1 ORDER BY id DESC limit 1 ", nativeQuery = true)
    CaseFollowupRecord queryFollowUpByCallId(String callId);
}
