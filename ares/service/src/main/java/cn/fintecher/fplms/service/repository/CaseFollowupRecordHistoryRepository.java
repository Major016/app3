package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseFollowupRecord;
import cn.fintecher.fplms.entity.domain.CaseFollowupRecordHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;


/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 17:54 2020/12/18
 */
public interface CaseFollowupRecordHistoryRepository extends JpaRepository<CaseFollowupRecordHistory,Long>, QuerydslPredicateExecutor<CaseFollowupRecordHistory> {

    /**
     * findFirstByCaseNumberAndCallId
     * @param caseNumber caseNumber
     * @param callId callId
     * @return CaseFollowupRecordHistoryRepository
     */
    CaseFollowupRecordHistory findFirstByCaseNumberAndCallId(String caseNumber, String callId);
}
