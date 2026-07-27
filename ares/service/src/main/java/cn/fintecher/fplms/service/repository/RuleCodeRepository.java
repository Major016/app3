package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.OutSourceWay;
import cn.fintecher.fplms.entity.domain.RuleCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;

public interface RuleCodeRepository extends JpaRepository<RuleCode, Long>, QuerydslPredicateExecutor<RuleCode> {

    boolean existsByRuleCode(String ruleCode);

    boolean existsByRuleName(String ruleName);

    RuleCode findByRuleName(String ruleName);

    RuleCode findFirstByRuleCode(String ruleCode);

    @Query(value = "select * from plc_rule_code where status= 'ENABLED' and out_source_way =?1 and tenant_code=?2 ", nativeQuery = true)
    List<RuleCode> findByOutSourceWayAndTenantCode(String outSourceWay,String tenantCode);

    /**
     * @Description 分片查询自动委外规则码code
     **/
    @Query(value = "select `rule_code` from plc_rule_code where `status`= 'ENABLED' and `out_source_way`='AUTOMATIC' and (id mod ?1)=?2 and tenant_code=?3", nativeQuery = true)
    List<String> findAutomaticBySharding(int shardingTotal, int shardingItem,String tenantCode);

    RuleCode findFirstByRuleCodeAndStatus(String ruleCode, CommonState status);

}
