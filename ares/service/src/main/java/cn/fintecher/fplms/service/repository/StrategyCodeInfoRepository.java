package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.StrategyCodeInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

/**
 * @author wdy
 * @date 2021-12-24
 */
@Repository
public interface StrategyCodeInfoRepository extends JpaRepository<StrategyCodeInfo, Long>, QuerydslPredicateExecutor<StrategyCodeInfo> {
}
