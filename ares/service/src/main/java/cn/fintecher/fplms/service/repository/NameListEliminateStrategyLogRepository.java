package cn.fintecher.fplms.service.repository;


import cn.fintecher.fplms.entity.domain.NameListEliminateStrategyLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Author: chengyuanbo
 * @Date: 2020-11-26
 * @Description:
 */
public interface NameListEliminateStrategyLogRepository extends JpaRepository<NameListEliminateStrategyLog, Long>, QuerydslPredicateExecutor<NameListEliminateStrategyLog> {
}
