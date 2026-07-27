package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.enums.TurnGoal;
import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.common.enums.TurnType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.PlcAiCaseTurnRecord;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.repository.PlcAiCaseTurnRecordRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@Slf4j
public class PlcAiCaseTurnRecordService {

    @Autowired
    PlcAiCaseTurnRecordRepository plcAiCaseTurnRecordRepository;

    public PlcAiCaseTurnRecord getAiShiftOutRecord(CaseInfo caseInfo, UserModel userModel, TurnType turnType){
        //规则码是否是AI属性
        if (caseInfo.getRuleCategory() == null
                || !RuleCategory.AI.name().equals(caseInfo.getRuleCategory().name())) {
            return null;
        }
        //查询最近一条AI流转流水
        PlcAiCaseTurnRecord AiCaseTurnRecord = plcAiCaseTurnRecordRepository.findFirstByCaseNumberOrderByCreatedAtDesc(caseInfo.getCaseNumber());
        if (AiCaseTurnRecord == null){
            return null;
        }
        if (TurnGoal.SHIFT_TO.name().equals(AiCaseTurnRecord.getTurnGoal().name())) {
            //增加转出
            return buildAiCaseRecord(caseInfo.getCaseNumber(),
                                     AiCaseTurnRecord.getRuleCode(),
                                     turnType,
                                     TurnGoal.SHIFT_OUT,
                                     userModel.getUserId(),
                                     userModel.getRealName(),
                                     AiCaseTurnRecord.getCaseTurnInTime());
        }
        return null;
    }

    public PlcAiCaseTurnRecord buildAiCaseRecord(String caseNumebr,
                                               String ruleCode,
                                               TurnType turnType,
                                               TurnGoal turnGoal,
                                               Long operatorId,
                                               String OperatorRealName,
                                               Date CaseTurnInTime){
        Date now = new Date();
        PlcAiCaseTurnRecord plcAiCaseTurnRecord = new PlcAiCaseTurnRecord();
        plcAiCaseTurnRecord.setCaseNumber(caseNumebr);
        plcAiCaseTurnRecord.setTurnType(turnType);
        plcAiCaseTurnRecord.setRuleCode(ruleCode);
        plcAiCaseTurnRecord.setTurnProperty(TurnProperty.MAJOR);
        plcAiCaseTurnRecord.setCurrentCollectorId(Constant.AI_CURRENT_COLLECTOR_ID);
        plcAiCaseTurnRecord.setCurrentCollectorName(Constant.AI);
        plcAiCaseTurnRecord.setDeptId(Constant.AI_CURRENT_COLLECTOR_ID);
        plcAiCaseTurnRecord.setDeptName(Constant.AI);
        plcAiCaseTurnRecord.setCaseTurnTime(now);
        plcAiCaseTurnRecord.setTurnGoal(turnGoal);
        plcAiCaseTurnRecord.setOperatorId(operatorId);
        plcAiCaseTurnRecord.setOperatorRealName(OperatorRealName);
        plcAiCaseTurnRecord.setCaseTurnInTime(CaseTurnInTime);
        return plcAiCaseTurnRecord;
    }


}
