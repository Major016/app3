package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.ManualDayJobLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * 外呼平台
 */
public interface ManualDayJobRepository extends JpaRepository<ManualDayJobLog, Long>, QuerydslPredicateExecutor<ManualDayJobLog> {
}
