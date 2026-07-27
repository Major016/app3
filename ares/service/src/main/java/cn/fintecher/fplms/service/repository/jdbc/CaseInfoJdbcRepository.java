package cn.fintecher.fplms.service.repository.jdbc;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Date;

@Repository
@Slf4j
public class CaseInfoJdbcRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 查询当前批次case_result_info表某规则码下总案件数量(只包含能够委外的)
     */
    public Long queryTotalCaseByRuleCode(String ruleCode, String jobBatchNo) {
        String sql = "SELECT IFNULL(count(*),0) FROM plc_case_info c,plc_case_result_info r" +
                " WHERE c.case_number = r.customer_no AND " +
                "r.batch_no = ? AND r.rule_code=? AND c.outsource_id IS NULL AND c.collection_status='入催'";
        return jdbcTemplate.queryForObject(sql, Long.class, jobBatchNo, ruleCode);
    }

    /**
     * 查询当前批次case_result_info表某规则码下总逾期金额(只包含能够委外的)
     */
    public BigDecimal queryTotalOverdueAmountByRuleCode(String ruleCode, String jobBatchNo) {
        String sql = "SELECT IFNULL(sum(c.total_overdue_amount),0) FROM plc_case_info c,plc_case_result_info r " +
                "WHERE c.case_number = r.customer_no AND  batch_no = ? AND r.rule_code=? AND c.outsource_id IS NULL AND c.collection_status='入催'";
        return jdbcTemplate.queryForObject(sql, BigDecimal.class, jobBatchNo, ruleCode);
    }

    /**
     * 查询当前批次case_result_info表某规则码下总欠款金额(只包含能够委外的)
     */
    public BigDecimal queryTotalUnpaidAmountByRuleCode(String ruleCode, String jobBatchNo) {
        String sql = "SELECT IFNULL(sum(c.total_unpaid_amount),0) FROM plc_case_info c,plc_case_result_info r " +
                "WHERE c.case_number = r.customer_no AND  batch_no = ? AND r.rule_code=? AND c.outsource_id IS NULL AND c.collection_status='入催'";
        return jdbcTemplate.queryForObject(sql, BigDecimal.class, jobBatchNo, ruleCode);
    }

    /**
     * 根据客户号查询委外留存到期日
     */
    public Date queryEntrustEndDateByCaseNumber(String caseNumber) {
        String sql = "SELECT entrust_end_date FROM plc_case_info c" +
                " WHERE c.case_number = ? " ;
        return jdbcTemplate.queryForObject(sql, Date.class, caseNumber);
    }

}
