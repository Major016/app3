package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcRecommendRuleFlag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface PlcRecommendRuleFlagRepository extends JpaRepository<PlcRecommendRuleFlag, Long>, QuerydslPredicateExecutor<PlcRecommendRuleFlag> {


    @Modifying
    @Transactional(rollbackFor = Exception.class)
    @Query(value = "update plc_recommend_rule_flag set status =?1 ,updated_at =now() where rule_code in (?2) and batch_no =?3 ",nativeQuery = true)
    void updateRecommendRuleFlagStatus(String status ,List<String> ruleCodes,String batchNo);
}
