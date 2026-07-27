package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.DateStrategy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @ClassName: DateStrategyRepository
 * @Author: xixi.wang
 * @Date: 2020/11/20 14:09
 * @Version: 1.0
 * @Description:
 */
public interface DateStrategyRepository extends JpaRepository<DateStrategy, Long>, QuerydslPredicateExecutor<DateStrategy> {
}
