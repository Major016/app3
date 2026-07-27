package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.HandleHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface HandleHistoryRepository extends JpaRepository<HandleHistory,Long>,QuerydslPredicateExecutor<HandleHistory> {
}
