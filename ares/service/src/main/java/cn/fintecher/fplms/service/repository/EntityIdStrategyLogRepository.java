package cn.fintecher.fplms.service.repository;


import cn.fintecher.fplms.entity.domain.EntityIdStrategyConfigLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Author: chengyuanbo
 * @Date: 2020-11-20
 * @Description:
 */
public interface EntityIdStrategyLogRepository extends JpaRepository<EntityIdStrategyConfigLog, Long>, QuerydslPredicateExecutor<EntityIdStrategyConfigLog> {
}
