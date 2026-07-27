package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.DateStrategyLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @ClassName: DateStrategyLogRepository
 * @Author: xixi.wang
 * @Date: 2020/11/23 17:29
 * @Version: 1.0
 * @Description:
 */
public interface DateStrategyLogRepository extends JpaRepository<DateStrategyLog, Long>, QuerydslPredicateExecutor<DateStrategyLog> {
}
