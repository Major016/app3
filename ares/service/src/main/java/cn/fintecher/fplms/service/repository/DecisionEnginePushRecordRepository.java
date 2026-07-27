package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.DecisionEnginePushRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface DecisionEnginePushRecordRepository extends JpaRepository<DecisionEnginePushRecord, Long>, QuerydslPredicateExecutor<DecisionEnginePushRecord> {
}
