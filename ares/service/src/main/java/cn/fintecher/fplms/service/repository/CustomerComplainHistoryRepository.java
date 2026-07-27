package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CustomerComplainHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface CustomerComplainHistoryRepository extends JpaRepository<CustomerComplainHistory, Long>, QuerydslPredicateExecutor<CustomerComplainHistory> {
}
