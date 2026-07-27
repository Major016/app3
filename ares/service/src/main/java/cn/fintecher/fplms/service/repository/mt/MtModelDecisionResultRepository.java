package cn.fintecher.fplms.service.repository.mt;

import cn.fintecher.fplms.entity.middletable.MtModelDecisionResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MtModelDecisionResultRepository extends JpaRepository<MtModelDecisionResult, Long>, QuerydslPredicateExecutor<MtModelDecisionResult> {

    @Query(value = "select distinct rule_code from mt_model_decision_result where batch_no = ?1 ", nativeQuery = true)
    List<String> findRuleCodeBybatchNo(String batchNo);


}
