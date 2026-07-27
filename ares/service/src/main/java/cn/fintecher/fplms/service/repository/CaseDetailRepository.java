package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.report.CaseDetailReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;


public interface CaseDetailRepository extends JpaRepository<CaseDetailReport, Long>, QuerydslPredicateExecutor<CaseDetailReport> {
}
