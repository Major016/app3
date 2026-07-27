package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.RuleCodeModifyLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface QueueModifyLogRepository  extends JpaRepository<RuleCodeModifyLog,Long>,QuerydslPredicateExecutor<RuleCodeModifyLog> {
}
