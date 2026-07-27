package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.MonthAllocatedRecord;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.repository.MonthAllocatedRecRepository;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.utils.AlgorithmUtils;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Author: chenyuhu
 * @Date: 2021/6/7 16:29
 * @Description:
 */
@Service
public class MonthAllotRecordService {
    @Autowired
    private MonthAllocatedRecRepository monthAllocatedRecRepository;

    @Autowired
    private SwitchConfigs switchConfigs;

    /**
     * 初始化月度分案记录数据
     *
     * @return
     */
    public void allocatedRecData(CaseInfo caseInfo, AllotRunningModel runDistributeModel, Map<Long, MonthAllocatedRecord> queueAllocatedRecMap) {
        Long handleId = runDistributeModel.getHandleId();
        MonthAllocatedRecord monthAllocatedRecord = queueAllocatedRecMap.get(handleId);
        if (Objects.isNull(monthAllocatedRecord)) {
            MonthAllocatedRecord newMonthAllocatedRecord = new MonthAllocatedRecord();
            newMonthAllocatedRecord.setUserId(handleId);
            newMonthAllocatedRecord.setHandleCode(runDistributeModel.getCollectorCode());
            newMonthAllocatedRecord.setAllocatedNumber(1);
            newMonthAllocatedRecord.setAllocatedAmount(this.getAmountByRuleCode(runDistributeModel.getAmountType(),caseInfo));
            queueAllocatedRecMap.put(handleId, newMonthAllocatedRecord);
        } else {
            monthAllocatedRecord.setAllocatedNumber(Math.addExact(1, monthAllocatedRecord.getAllocatedNumber()));
            monthAllocatedRecord.setAllocatedAmount(monthAllocatedRecord.getAllocatedAmount().add(this.getAmountByRuleCode(runDistributeModel.getAmountType(),caseInfo)));
            queueAllocatedRecMap.put(handleId, monthAllocatedRecord);
        }
    }

    public BigDecimal getAmountByRuleCode(String amountType, CaseInfo caseInfo) {
        // 开关未开，返回逾期总金额
        if (!Objects.equals(switchConfigs.getAresTelNewAlgorithmSwitch(), 1)) {
            return caseInfo.getTotalOverdueAmount();
        }
        return AlgorithmUtils.getAmountByAmountType(caseInfo, amountType);
    }

    public void saveAllMonthAllotRecord(List<MonthAllocatedRecord> monthAllocatedRecordList, RuleCode ruleCode, TurnProperty turnProperty) {
        if (null != monthAllocatedRecordList) {
            monthAllocatedRecordList.forEach(record -> {
                if (record.getId() == null) {
                    record.setRuleCode(ruleCode.getRuleCode());
                    record.setAllocatedMonth(LocalDateUtils.getCurrentMonth());
                    record.setAllocatedYear(LocalDateUtils.getCurrentYear());
                    record.setTurnProperty(turnProperty);
                    record.setCreatedAt(new Date());
                }
                record.setUpdatedAt(new Date());
            });
            monthAllocatedRecRepository.saveAll(monthAllocatedRecordList);
        }
    }


}
