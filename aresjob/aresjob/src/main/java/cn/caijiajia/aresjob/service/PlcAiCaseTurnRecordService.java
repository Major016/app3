package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcAiCaseTurnRecord;
import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.ares.mapper.PlcAiCaseTurnRecordMapper;
import cn.caijiajia.aresjob.enums.*;
import cn.caijiajia.aresjob.model.UserModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@Slf4j
public class PlcAiCaseTurnRecordService {


    @Autowired
    private PlcAiCaseTurnRecordMapper plcAiCaseTurnRecordMapper;

    public PlcAiCaseTurnRecord getAiShiftOutRecord(PlcCaseInfo caseInfo, UserModel userModel, TurnType turnType){
        try {
            //规则码是否是AI属性
            if (!RuleCategory.AI.name().equals(caseInfo.getRuleCategory())) {
                return null;
            }
            //查询最近一条AI流转流水
            PlcAiCaseTurnRecord AiCaseTurnRecord = plcAiCaseTurnRecordMapper.findFirstByCaseNumberOrderByCreatedAtDesc(caseInfo.getCaseNumber());
            if (AiCaseTurnRecord == null){
                return null;
            }
            if (TurnGoal.SHIFT_TO.name().equals(AiCaseTurnRecord.getTurnGoal())) {
                //增加转出
                return buildAiCaseRecord(caseInfo.getCaseNumber(),
                        AiCaseTurnRecord.getRuleCode(),
                        turnType,
                        TurnGoal.SHIFT_OUT,
                        userModel.getUserId(),
                        userModel.getRealName(),
                        AiCaseTurnRecord.getCaseTurnInTime());
            }
        }catch (Exception e){
            log.error("构建AI案件流转流水异常，客户号：{}", caseInfo.getCaseNumber(), e);
        }
        return null;
    }

    public void saveAiShiftToRecord(String caseNumber){

    }

    public PlcAiCaseTurnRecord buildAiCaseRecord(String caseNumebr,
                                                 String ruleCode,
                                                 TurnType turnType,
                                                 TurnGoal turnGoal,
                                                 Long operatorId,
                                                 String OperatorRealName,
                                                 Date caseTurnInTime){
        Date now = new Date();
        PlcAiCaseTurnRecord plcAiCaseTurnRecord = new PlcAiCaseTurnRecord();
        plcAiCaseTurnRecord.setCaseNumber(caseNumebr);
        plcAiCaseTurnRecord.setTurnType(turnType.name());
        plcAiCaseTurnRecord.setRuleCode(ruleCode);
        plcAiCaseTurnRecord.setTurnProperty(TurnProperty.MAJOR.name());
        plcAiCaseTurnRecord.setCurrentCollectorId(Constants.AI_CURRENT_COLLECTOR_ID);
        plcAiCaseTurnRecord.setCurrentCollectorName(Constants.AI);
        plcAiCaseTurnRecord.setDeptId(Constants.AI_CURRENT_COLLECTOR_ID);
        plcAiCaseTurnRecord.setDeptName(Constants.AI);
        plcAiCaseTurnRecord.setCaseTurnTime(now);
        plcAiCaseTurnRecord.setTurnGoal(turnGoal.name());
        plcAiCaseTurnRecord.setOperatorId(operatorId);
        plcAiCaseTurnRecord.setOperatorRealName(OperatorRealName);
        plcAiCaseTurnRecord.setCaseTurnInTime(caseTurnInTime);
        return plcAiCaseTurnRecord;
    }


}
