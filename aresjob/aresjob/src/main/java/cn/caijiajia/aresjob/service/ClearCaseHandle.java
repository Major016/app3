package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoRecord;
import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoRecordExample;
import cn.caijiajia.aresjob.ares.domain.PlcCaseTurnRecord;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoExtMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoRecordExtMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoRecordMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseTurnRecordExtMapper;
import cn.caijiajia.aresjob.enums.RuleCategory;
import cn.caijiajia.aresjob.enums.TurnGoal;
import cn.caijiajia.aresjob.enums.TurnProperty;
import cn.caijiajia.aresjob.enums.TurnType;
import cn.caijiajia.aresjob.util.SystemUserConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 更新案件相关信息
 */
@Component
@Slf4j
public class ClearCaseHandle {

    @Autowired
    private PlcCaseTurnRecordExtMapper plcCaseTurnRecordExtMapper;

    @Autowired
    private PlcCaseInfoRecordExtMapper plcCaseInfoRecordExtMapper;
    @Autowired
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;

    @Autowired
    private PlcCaseInfoExtMapper plcCaseInfoExtMapper;

    @Autowired
    private CaseTurnRecordService caseTurnRecordService;

    /**
     * 根据案件id进行初始化
     */
    public void updateCaseHandleByCaseNumber(List<String> caseNumberList, TurnGoal turnGoal, TurnType turnType) {
        if (!CollectionUtils.isEmpty(caseNumberList)) {
            ArrayList<PlcCaseTurnRecord> turnRecords = new ArrayList<>();
            try {
                PlcCaseInfoRecordExample plcCaseInfoRecordExample = new PlcCaseInfoRecordExample();
                plcCaseInfoRecordExample.createCriteria().andCaseNumberIn(caseNumberList);
                List<PlcCaseInfoRecord> all = plcCaseInfoRecordMapper.selectByExample(plcCaseInfoRecordExample);
                if (!CollectionUtils.isEmpty(all)) {
                    all.forEach(caseInfoRecord -> {
                        if (caseInfoRecord.getCurrentCollectorId() != null && caseInfoRecord.getCurrentCollectorId() != 0L) {
                            turnRecords.add(getCaseFlowRecord(caseInfoRecord, turnGoal, turnType, TurnProperty.MAJOR));
                        }
                        if (caseInfoRecord.getCurrentDeptId() != null && caseInfoRecord.getCurrentDeptId() != 0L
                                && Objects.equals(caseInfoRecord.getRuleCategory(), RuleCategory.OUTER.name())) {
                            caseInfoRecord.setCurrentCollectorId(null);
                            caseInfoRecord.setCurrentCollectorRealName(null);
                            turnRecords.add(getCaseFlowRecord(caseInfoRecord, turnGoal, turnType, TurnProperty.MAJOR));
                        }
                        if (caseInfoRecord.getAssistCollectorId() != null && caseInfoRecord.getAssistCollectorId() != 0L) {
                            turnRecords.add(getCaseFlowRecord(caseInfoRecord, turnGoal, turnType, TurnProperty.ASSIST));
                        }
                    });
                }
                try {
                    List<String> stringList = caseNumberList.stream().map(s -> "'" + s + "'").collect(Collectors.toList());
                    String caseNumberString = String.join(",", stringList);
                    plcCaseInfoExtMapper.updateAllocatedStatusByCaseNumberList(caseNumberString);
                } catch (Exception e) {
                    log.error("批量更新案件分配状态allocated_status失败,e", e);
                    caseNumberList.forEach(caseNumber -> {
                        log.info("案件分配状态批量更新失败,转为单条更新,caseNumber={}", caseNumber);
                        plcCaseInfoExtMapper.updateAllocatedStatusByCaseNumberList("'" + caseNumber + "'");
                    });
                }
                try {
                    List<String> stringList = caseNumberList.stream().map(s -> "'" + s + "'").collect(Collectors.toList());
                    String caseNumberString = String.join(",", stringList);
                    plcCaseInfoRecordExtMapper.deleteByCaseNumber(caseNumberString);
                } catch (Exception e) {
                    log.error("批量删除案件池表case_info_record数据失败", e);
                    caseNumberList.forEach(caseNumber -> {
                        log.info("批量删除案件池表失败,转为单条删除,caseNumber={}", caseNumber);
                        plcCaseInfoRecordExtMapper.deleteByCaseNumber("'" + caseNumber + "'");
                    });
                }
                if (CollectionUtils.isEmpty(turnRecords)) {
                    return;
                }
                turnRecords.forEach(caseTurnRecord -> caseTurnRecordService.setCaseTurnInTime(caseTurnRecord));
                plcCaseTurnRecordExtMapper.batchInsert(turnRecords);
            } catch (Exception e) {
                log.error("caseNumber={}催收资源清空失败", caseNumberList, e);
            }
        }
    }

    /**
     * 记录操作流水
     */
    public PlcCaseTurnRecord getCaseFlowRecord(PlcCaseInfoRecord caseInfoRecord, TurnGoal turnGoal, TurnType turnType, TurnProperty property) {
        PlcCaseTurnRecord turnRecord = new PlcCaseTurnRecord();
        turnRecord.setCaseNumber(caseInfoRecord.getCaseNumber());
        turnRecord.setTurnGoal(turnGoal.name());
        turnRecord.setTurnType(turnType.name());
        turnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        turnRecord.setDeptId(caseInfoRecord.getCurrentDeptId());
        turnRecord.setDeptName(caseInfoRecord.getDeptName());
        turnRecord.setTurnProperty(property.name());
        switch (property) {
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
        if (caseInfoRecord.getCurrentCollectorId() == null) {
            turnRecord.setLeaveDueDate(plcCaseInfoExtMapper.queryEntrustEndDateByCaseNumber(caseInfoRecord.getCaseNumber()));
        } else {
            turnRecord.setLeaveDueDate(Objects.equals(caseInfoRecord.getRuleCategory(), RuleCategory.OUTER.name()) ? plcCaseInfoExtMapper.queryEntrustEndDateByCaseNumber(caseInfoRecord.getCaseNumber()) : caseInfoRecord.getCaseExpireDate());
        }
        Date now = new Date();
        turnRecord.setCaseTurnTime(now);
        turnRecord.setOperatorId(SystemUserConstant.SYSTEM_ID);
        turnRecord.setOperatorRealName(SystemUserConstant.SYSTEM_STR);
        turnRecord.setCreatedAt(now);
        turnRecord.setUpdatedAt(now);
        return turnRecord;
    }
}
