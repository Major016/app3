package cn.fintecher.fplms.service.job.caseinit;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.enums.TurnGoal;
import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.common.enums.TurnType;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.EnumUtil;
import cn.fintecher.fplms.entity.domain.CaseInfoRecordJdbc;
import cn.fintecher.fplms.entity.domain.CaseTurnRecord;
import cn.fintecher.fplms.service.repository.jdbc.CaseInfoJdbcRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
@Service
public class JdbcTempleteInParam {
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private CaseInfoJdbcRepository caseInfoJdbcRepository;

    /**
     * 示例
     */
    public List<CaseInfoRecordJdbc> getCaseInfoRecordJdbcs(List<String> param) {
        // 定义结果集
        List<CaseInfoRecordJdbc> result = null;

        // 拼接sql
        String sql = "select * from plc_case_info_record where 1=1 ";

        // 参数
        Map<String, Object> paramMap = new HashMap<>();

        if (!CollectionUtils.isEmpty(param)) {
            sql += "and case_number in (:case_number) ";
            paramMap.put("case_number", param);
        }else {
            return null;
        }


        // 查询
        NamedParameterJdbcTemplate jdbc = new NamedParameterJdbcTemplate(jdbcTemplate);
        result = jdbc.query(sql, paramMap, new RowMapper<CaseInfoRecordJdbc>() {
            @Override
            public CaseInfoRecordJdbc mapRow(ResultSet rs, int index) throws SQLException {
                String caseNumber = rs.getString("case_number");
                String ruleCode = rs.getString("rule_code");
                Long deptId = rs.getLong("current_dept_id");
                String deptName = rs.getString("dept_name");
                Long assistCollectorId = rs.getLong("assist_collector_id");
                Long assistDeptId = rs.getLong("assist_dept_id");
                String assistCollectorRealName = rs.getString("assist_collector_real_name");
                String assistDeptCode = rs.getString("assist_dept_code");
                Date assistCaseExpireDate = rs.getDate("assist_case_expire_date");
                Long currentCollectorId = rs.getLong("current_collector_id");
                String currentCollectorRealName = rs.getString("current_collector_real_name");
                Date caseExpireDate = rs.getDate("case_expire_date");
                Long operatorId = rs.getLong("operator_id");
                String assistDeptName = rs.getString("assist_dept_name");
                String ruleCategory = rs.getString("rule_category");
                String tenantCode = rs.getString("tenant_code");
                CaseInfoRecordJdbc caseInfoRecord = new CaseInfoRecordJdbc();
                caseInfoRecord.setCaseNumber(caseNumber);
                caseInfoRecord.setRuleCode(ruleCode);
                caseInfoRecord.setDeptId(deptId==0L?null:deptId);
                caseInfoRecord.setDeptName(deptName);
                caseInfoRecord.setCurrentCollectorId(currentCollectorId ==0L?null:currentCollectorId);
                caseInfoRecord.setCurrentCollectorRealName(currentCollectorRealName);
                caseInfoRecord.setCaseExpireDate(caseExpireDate);
                caseInfoRecord.setOperatorId(operatorId);
                caseInfoRecord.setAssistCollectorId(assistCollectorId==0L?null:assistCollectorId);
                caseInfoRecord.setAssistDeptId(assistDeptId==0L?null:assistDeptId);
                caseInfoRecord.setAssistCollectorRealName(assistCollectorRealName);
                caseInfoRecord.setAssistDeptCode(assistDeptCode);
                caseInfoRecord.setAssistCaseExpireDate(assistCaseExpireDate);
                caseInfoRecord.setAssistDeptName(assistDeptName);
                caseInfoRecord.setRuleCategory((RuleCategory) EnumUtil.getEnumByKey("RuleCategory",ruleCategory));
                caseInfoRecord.setTenantCode(tenantCode);
                return caseInfoRecord;
            }
        });
        // 返回查询结果
        return result;
    }
    /**
     * 记录操作流水
     */
    public CaseTurnRecord getCaseFlowRecord(CaseInfoRecordJdbc caseInfoRecord, TurnGoal turnGoal , TurnType turnType, TurnProperty property){
        CaseTurnRecord turnRecord = new CaseTurnRecord();
        turnRecord.setCaseNumber(caseInfoRecord.getCaseNumber());
        turnRecord.setTurnGoal(turnGoal);
        turnRecord.setTurnType(turnType);
        turnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        switch (property){
            case MAJOR:
                turnRecord.setDeptId(caseInfoRecord.getDeptId());
                turnRecord.setDeptName(caseInfoRecord.getDeptName());
                turnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
                turnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
                break;
            case ASSIST:
                turnRecord.setDeptId(caseInfoRecord.getAssistDeptId());
                turnRecord.setDeptName(caseInfoRecord.getAssistDeptName());
                turnRecord.setCurrentCollectorId(caseInfoRecord.getAssistCollectorId());
                turnRecord.setCurrentCollectorName(caseInfoRecord.getAssistCollectorRealName());
                break;
            default:
                break;
        }
        turnRecord.setTurnProperty(property);
        turnRecord.setLeaveDueDate(caseInfoRecord.getCaseExpireDate()!=null?caseInfoRecord.getCaseExpireDate():caseInfoJdbcRepository.queryEntrustEndDateByCaseNumber(caseInfoRecord.getCaseNumber()));
        turnRecord.setCaseTurnTime(new Date());
        turnRecord.setOperatorId(Constants.SYSTEM_ID);
        turnRecord.setOperatorRealName(Constants.SYSTEM_STR);
        turnRecord.setCreatedAt(new Date());
        turnRecord.setUpdatedAt(new Date());
        return turnRecord;
    }
}
