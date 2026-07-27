package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcRecommendCase;
import cn.fintecher.fplms.entity.domain.PlcRecommendRuleFlag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface PlcRecommendCaseRepository extends JpaRepository<PlcRecommendCase, Long>, QuerydslPredicateExecutor<PlcRecommendCase> {

}
