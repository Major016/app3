package cn.fintecher.fplms.service.repository;


import cn.fintecher.fplms.entity.domain.OutCompanyDistributeConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OutCompanyDistributeConfigRepository extends JpaRepository<OutCompanyDistributeConfig, Long>, QuerydslPredicateExecutor<OutCompanyDistributeConfig> {
    List<OutCompanyDistributeConfig> findByRuleCode(String ruleCode);
    List<OutCompanyDistributeConfig> findByRuleCodeAndCompanyIdIn(String ruleCode, List<Long> companyIdList);
}
