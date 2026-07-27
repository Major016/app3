package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseRemark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Author: chengyuanbo
 * @Description: 案件批注
 * @Date 2018/10/18
 */
public interface CaseRemarkRepository extends JpaRepository<CaseRemark, Long>, QuerydslPredicateExecutor<CaseRemark> {
    @Query(value = "select contents from plc_case_remark where case_number = ?1 order by created_at desc limit 1",nativeQuery = true)
    String findBycaseNumber(String caseNumber);
}
