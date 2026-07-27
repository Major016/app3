package cn.fintecher.fplms.service.job;

import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.enums.TurnGoal;
import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.common.enums.TurnType;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.entity.domain.CaseInfoRecordJdbc;
import cn.fintecher.fplms.entity.domain.CaseTurnRecord;
import cn.fintecher.fplms.service.job.caseinit.JdbcTempleteInParam;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.CaseTurnRecordRepository;
import cn.fintecher.fplms.service.repository.jdbc.CaseInfoJdbcRepository;
import cn.fintecher.fplms.service.service.CaseTurnRecordService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 更新案件相关信息
 */
@Component
public class ClearCaseHandle {
    protected final Logger logger = LoggerFactory.getLogger(ClearCaseHandle.class);
    @Autowired
    private CaseTurnRecordRepository turnRecordRepository;
    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private JdbcTempleteInParam jdbcTempleteInParam;
    @Autowired
    private CaseInfoJdbcRepository caseInfoJdbcRepository;

    @Autowired
    private CaseTurnRecordService caseTurnRecordService;
    /**
     * 根据案件id进行初始化
     */
    public void updateCaseHandleByCaseId(List<String> ids,TurnGoal turnGoal,TurnType turnType) {
        if(!CollectionUtils.isEmpty(ids)){
            ArrayList<CaseTurnRecord> turnRecords = new ArrayList<>();
            try {
                List<CaseInfoRecordJdbc> all = jdbcTempleteInParam.getCaseInfoRecordJdbcs(ids);
                if(!IterableUtils.isEmpty(all)){
                    all.forEach(caseInfoRecord -> {
                        if (caseInfoRecord.getCurrentCollectorId()!=null){
                            turnRecords.add(getCaseFlowRecord(caseInfoRecord,turnGoal ,turnType,TurnProperty.MAJOR));
                        }
                        if(caseInfoRecord.getDeptId() != null && caseInfoRecord.getRuleCategory()==RuleCategory.OUTER){
                            caseInfoRecord.setCurrentCollectorId(null);
                            caseInfoRecord.setCurrentCollectorRealName(null);
                            turnRecords.add(getCaseFlowRecord(caseInfoRecord,turnGoal ,turnType,TurnProperty.MAJOR));
                        }
                        if(caseInfoRecord.getAssistCollectorId()!=null){
                            turnRecords.add(getCaseFlowRecord(caseInfoRecord,turnGoal ,turnType,TurnProperty.ASSIST));
                        }
                    });
                }
                try {
                    caseInfoRepository.updateCaseInfoByCase(ids);
                } catch (Exception e) {
                    logger.error("批量更新案件分配状态allocated_status失败,e", e);
                    ids.forEach(caseNumber -> {
                        logger.info("案件分配状态批量更新失败,转为单条更新,caseNumber={}",caseNumber);
                        caseInfoRepository.updateCaseInfoByCase(Collections.singletonList(caseNumber));
                    });
                }
                try {
                    caseInfoRecordRepository.clearRecordByCase(ids);
                } catch (Exception e) {
                    logger.error("批量删除案件池表case_info_record数据失败",e);
                    ids.forEach(caseNumber -> {
                        logger.info("批量删除案件池表失败,转为单条删除,caseNumber={}",caseNumber);
                        caseInfoRecordRepository.clearRecordByCase(Collections.singletonList(caseNumber));
                    });
                }
                turnRecords.forEach(caseTurnRecord -> caseTurnRecordService.setCaseTurnInTime(caseTurnRecord));
                turnRecordRepository.saveAll(turnRecords);
            }catch(Exception e){
                logger.error("催收资源清空失败",e);
            }
        }
    }

    /**
     * 记录操作流水
     */
    public CaseTurnRecord getCaseFlowRecord(CaseInfoRecordJdbc caseInfoRecord,TurnGoal turnGoal ,TurnType turnType,TurnProperty property){
        CaseTurnRecord turnRecord = new CaseTurnRecord();
        turnRecord.setCaseNumber(caseInfoRecord.getCaseNumber());
        turnRecord.setTurnGoal(turnGoal);
        turnRecord.setTurnType(turnType);
        turnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        turnRecord.setDeptId(caseInfoRecord.getDeptId());
        turnRecord.setDeptName(caseInfoRecord.getDeptName());
        turnRecord.setTurnProperty(property);
        switch (property){
            case MAJOR:
                turnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
                turnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
                break;
            case ASSIST:
                turnRecord.setCurrentCollectorId(caseInfoRecord.getAssistCollectorId());
                turnRecord.setCurrentCollectorName(caseInfoRecord.getAssistCollectorRealName());
                break;
            default:
                break;
        }
        if(caseInfoRecord.getCurrentCollectorId()==null){
            turnRecord.setLeaveDueDate(caseInfoJdbcRepository.queryEntrustEndDateByCaseNumber(caseInfoRecord.getCaseNumber()));
        }else{
            turnRecord.setLeaveDueDate(Objects.equals(caseInfoRecord.getRuleCategory(), RuleCategory.OUTER) ? caseInfoJdbcRepository.queryEntrustEndDateByCaseNumber(caseInfoRecord.getCaseNumber()): caseInfoRecord.getCaseExpireDate());
        }
        turnRecord.setCaseTurnTime(new Date());
        turnRecord.setOperatorId(Constants.SYSTEM_ID);
        turnRecord.setOperatorRealName(Constants.SYSTEM_STR);
        turnRecord.setCreatedAt(new Date());
        turnRecord.setUpdatedAt(new Date());
        return turnRecord;
    }
}
