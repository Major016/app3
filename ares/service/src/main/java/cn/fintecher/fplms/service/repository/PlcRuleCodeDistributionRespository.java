package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcRuleCodeDistribution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.util.List;

/**
 * PlcRuleCodeDistributionRespository
 */
public interface PlcRuleCodeDistributionRespository extends JpaRepository<PlcRuleCodeDistribution,Long>, QuerydslPredicateExecutor<PlcRuleCodeDistribution> {


    @Query(value = "select * from plc_rule_code_distribution where batch_no=?1 and status='INIT'", nativeQuery = true)
    List<PlcRuleCodeDistribution> findByBatchNo(String batchNo);

    @Modifying
    @Transactional
    @Query(value = "update plc_rule_code_distribution set status='DONE' where batch_no = ?1 and rule_code=?2 and status='INIT'",nativeQuery = true)
    void updatePlcRuleCodeDistributionByBatchNo(String batchNo, String ruleCode);
}
