package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseApplyRecordHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface ApplyRecordRepository extends JpaRepository<CaseApplyRecordHistory, Long>, QuerydslPredicateExecutor<CaseApplyRecordHistory> {
}
