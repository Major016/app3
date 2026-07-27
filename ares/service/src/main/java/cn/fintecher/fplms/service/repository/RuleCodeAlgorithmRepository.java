package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.RuleCodeAlgorithm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

/**
 * feiyang.duan
 */
@Repository
public interface RuleCodeAlgorithmRepository extends JpaRepository<RuleCodeAlgorithm, Long>, QuerydslPredicateExecutor<RuleCodeAlgorithm> {


}
