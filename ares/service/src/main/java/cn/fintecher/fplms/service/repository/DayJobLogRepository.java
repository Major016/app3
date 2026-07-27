package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.DayJobLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface DayJobLogRepository  extends JpaRepository<DayJobLog, Long>, QuerydslPredicateExecutor<DayJobLog> {
}
