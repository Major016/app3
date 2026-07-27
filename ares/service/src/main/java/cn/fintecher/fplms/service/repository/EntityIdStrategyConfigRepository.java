package cn.fintecher.fplms.service.repository;


import cn.fintecher.fplms.entity.domain.EntityIdStrategyConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Author: chengyuanbo
 * @Date: 2020-11-20
 * @Description:
 */
public interface EntityIdStrategyConfigRepository extends JpaRepository<EntityIdStrategyConfig, Long>, QuerydslPredicateExecutor<EntityIdStrategyConfig> {
}
