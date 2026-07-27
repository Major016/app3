package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.RuleEliminateStrategyLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @ClassName: RuleEliminateStrategyRepository
 * @Author: xixi.wang
 * @Date: 2020/11/23 15:17
 * @Version: 1.0
 */
public interface RuleEliminateStrategyLogRepository extends JpaRepository<RuleEliminateStrategyLog, Long>, QuerydslPredicateExecutor<RuleEliminateStrategyLog> {
}
