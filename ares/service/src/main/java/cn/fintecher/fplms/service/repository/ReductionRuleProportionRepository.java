package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.ReductionRuleProportion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;

/**
 * 减免比例规则表
 *
 * @author shijianpeng
 */
public interface ReductionRuleProportionRepository extends JpaRepository<ReductionRuleProportion, Long>, QuerydslPredicateExecutor<ReductionRuleProportion> {

    /**
     * 根据减免规则Code删除
     *
     * @param reductionRuleCode 减免规则Code
     * @return int
     */
    @Modifying
    @Query(value = "delete from plc_reduction_rule_proportion where reduction_rule_code = ?1", nativeQuery = true)
    int deleteByReductionRuleCode(String reductionRuleCode);

    /**
     * 根据减免规则Code查询
     *
     * @param reductionRuleCode 减免规则Code
     * @return List<ReductionRuleProportion
     */
    List<ReductionRuleProportion> findByReductionRuleCode(String reductionRuleCode);

}
