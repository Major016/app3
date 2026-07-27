package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseAction;
import cn.fintecher.fplms.entity.domain.CaseFollowupRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 17:54 2020/12/18
 */
public interface CaseActionRepository extends JpaRepository<CaseAction,Long>, QuerydslPredicateExecutor<CaseAction> {
    @Query(value = "select count(0) from plc_case_action where case_number = ?1 and date(updated_at) = date(now()) ", nativeQuery = true)
   int isExists(String caseNumber);
}
