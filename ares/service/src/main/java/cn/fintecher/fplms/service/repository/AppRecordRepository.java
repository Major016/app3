package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.AppRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface AppRecordRepository extends JpaRepository<AppRecord, Long>, QuerydslPredicateExecutor<AppRecord> {
}
