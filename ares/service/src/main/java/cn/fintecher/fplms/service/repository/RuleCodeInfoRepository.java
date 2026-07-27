package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.RuleCodeInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

/**
 * @author wdy
 * @date 2021-12-22
 */
@Repository
public interface RuleCodeInfoRepository extends JpaRepository<RuleCodeInfo, Long>, QuerydslPredicateExecutor<RuleCodeInfo> {
}
