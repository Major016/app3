package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.RuleEliminateStrategy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @ClassName: RuleEliminateStrategyRepository
 * @Author: xixi.wang
 * @Date: 2020/11/23 15:17
 * @Version: 1.0
 */
public interface RuleEliminateStrategyRepository extends JpaRepository<RuleEliminateStrategy, Long>, QuerydslPredicateExecutor<RuleEliminateStrategy> {
}
