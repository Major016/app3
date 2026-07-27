package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.QueueSignHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface QueueSignHistoryRepository extends JpaRepository<QueueSignHistory,Long>,QuerydslPredicateExecutor<QueueSignHistory> {
}
