package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.ReductionMonthData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * 减免月度数据
 *
 * @author shijianpeng
 */
public interface ReductionMonthDataRepository extends JpaRepository<ReductionMonthData, Long>, QuerydslPredicateExecutor<ReductionMonthData> {

    /**
     * 根据月份+规则码查询
     *
     * @param monthKey monthKey
     * @param ruleCode ruleCode
     * @return ReductionMonthData
     */
    @Query(value = "select * from plc_reduction_month_data where month_key = ?1 and rule_code = ?2 limit 0,1",
            nativeQuery = true)
    ReductionMonthData queryByMonthAndRuleCode(String monthKey, String ruleCode);

}
