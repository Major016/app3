package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.StrategyRecordSearch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 18:39 2020/12/18
 */
public interface StrategyRecordSearchRepository extends JpaRepository<StrategyRecordSearch,Long>, QuerydslPredicateExecutor<StrategyRecordSearch> {
}
