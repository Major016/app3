package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.ares.domain.PlcMonthAllocatedRec;
import cn.caijiajia.aresjob.ares.domain.PlcRuleCode;
import cn.caijiajia.aresjob.ares.mapper.PlcMonthAllocatedRecMapper;
import cn.caijiajia.aresjob.config.SwitchConfigs;
import cn.caijiajia.aresjob.enums.TurnProperty;
import cn.caijiajia.aresjob.model.AllotRunningModel;
import cn.caijiajia.aresjob.util.AlgorithmUtils;
import cn.caijiajia.aresjob.util.LocalDateUtils;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@Slf4j
public class MonthAllotRecordService {

    private static final Logger logger = LoggerFactory.getLogger(MonthAllotRecordService.class);


    @Autowired
    private SwitchConfigs switchConfigs;
    @Autowired
    private PlcMonthAllocatedRecMapper plcMonthAllocatedRecMapper;

    /**
     * 初始化月度分案记录数据
     *
     * @return
     */
    public void allocatedRecData(PlcCaseInfo caseInfo, AllotRunningModel runDistributeModel, Map<Long, PlcMonthAllocatedRec> queueAllocatedRecMap) {
        Long handleId = runDistributeModel.getHandleId();
        PlcMonthAllocatedRec monthAllocatedRecord = queueAllocatedRecMap.get(handleId);
        if (Objects.isNull(monthAllocatedRecord)) {
            PlcMonthAllocatedRec newMonthAllocatedRecord = new PlcMonthAllocatedRec();
            newMonthAllocatedRecord.setUserId(handleId);
            newMonthAllocatedRecord.setHandleCode(runDistributeModel.getCollectorCode());
            newMonthAllocatedRecord.setAllocatedNumber(1);
            newMonthAllocatedRecord.setAllocatedAmount(getAmountByRuleCode(runDistributeModel.getAmountType(), caseInfo));
            queueAllocatedRecMap.put(handleId, newMonthAllocatedRecord);
        } else {
            monthAllocatedRecord.setAllocatedNumber(Math.addExact(1, monthAllocatedRecord.getAllocatedNumber()));
            monthAllocatedRecord.setAllocatedAmount(monthAllocatedRecord.getAllocatedAmount().add(getAmountByRuleCode(runDistributeModel.getAmountType(), caseInfo)));
            queueAllocatedRecMap.put(handleId, monthAllocatedRecord);
        }
    }

    private BigDecimal getAmountByRuleCode(String amountType, PlcCaseInfo caseInfo) {
        // 开关未开，返回逾期总金额
        if (!Objects.equals(switchConfigs.getAresTelNewAlgorithmSwitch(), 1)) {
            return caseInfo.getTotalOverdueAmount();
        }
        return AlgorithmUtils.getAmountByAmountType(caseInfo, amountType);
    }

    public void saveAllMonthAllotRecord(List<PlcMonthAllocatedRec> monthAllocatedRecordList, PlcRuleCode ruleCode, TurnProperty turnProperty) {
        if (null != monthAllocatedRecordList) {
            monthAllocatedRecordList.forEach(record -> {
                if (record.getId() == null) {
                    record.setRuleCode(ruleCode.getRuleCode());
                    record.setAllocatedMonth(LocalDateUtils.getCurrentMonth());
                    record.setAllocatedYear(LocalDateUtils.getCurrentYear());
                    record.setTurnProperty(turnProperty.toString());
                    record.setCreatedAt(new Date());
                    record.setUpdatedAt(new Date());
                    plcMonthAllocatedRecMapper.insertSelective(record);
                }else{
                    record.setUpdatedAt(new Date());
                    plcMonthAllocatedRecMapper.updateByPrimaryKeySelective(record);
                }


            });
        }
    }
}
