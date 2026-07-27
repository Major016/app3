package cn.caijiajia.aresjob.service.dayClear;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoRecord;
import cn.caijiajia.aresjob.ares.domain.PlcCaseTurnRecord;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoRecordMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseTurnRecordMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.constant.ResourceClearConstant;
import cn.caijiajia.aresjob.enums.Constants;
import cn.caijiajia.aresjob.enums.TurnGoal;
import cn.caijiajia.aresjob.enums.TurnProperty;
import cn.caijiajia.aresjob.enums.TurnType;
import cn.caijiajia.aresjob.job.impl.RuleCodeResourceClearDate;
import cn.caijiajia.aresjob.service.CaseTurnRecordService;
import cn.caijiajia.aresjob.util.LocalDateUtils;
import cn.caijiajia.aresjob.util.SplitIndexUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class AssistOverDateResourceClear {

    @Autowired
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Autowired
    private RuleCodeResourceClearDate ruleCodeResourceClearDate;
    @Autowired
    private PlcCaseTurnRecordMapper plcCaseTurnRecordMapper;
    @Autowired
    private CaseTurnRecordService caseTurnRecordService;

    @Autowired
    private Configs configs;


    /**
     * 日切-电催协催到期回收
     */
    public void initCaseInfoByRuleCode() {
        List<String> caseNumberList = plcCaseInfoRecordMapper.findAssistExpireDateIsOver();
        log.info("开始执行协催留存到期日处理,开始时间:{},处理的数量:{}", LocalDateUtils.getDateStr(),caseNumberList.size());
        if(IterableUtils.isEmpty(caseNumberList)){
            return ;
        }
        updateCaseHandleByCaseInfoRecord(caseNumberList);
        log.info("结束执行协催留存到期日处理,开始时间:{}", LocalDateUtils.getDateStr());
    }

    private void updateCaseHandleByCaseInfoRecord(List<String> caseNumberList) {
        int dayClearBatchMaxCount = configs.getDayClearBatchMaxCount();
        List<List<String>> lists = SplitIndexUtil.groupListByQuantity(caseNumberList, dayClearBatchMaxCount);
        if(CollectionUtils.isEmpty(lists)){
            log.error("根据协催案件到期日数据进行初始化拆分id后为空");
            return;
        }
        Long [] arr = new Long[2];
        Long count = 0l;
        for (List<String> caseNumbers: lists){
            try {
                //查到相关需要清空的案件信息
                ArrayList<PlcCaseTurnRecord> turnRecords = new ArrayList<>();
                if(!CollectionUtils.isEmpty(caseNumbers)) {
                    List<PlcCaseInfoRecord> all = plcCaseInfoRecordMapper.findByCaseNumberList(caseNumbers);
                    if (!CollectionUtils.isEmpty(all)) {
                        all.forEach(caseInfoRecord -> {
                            turnRecords.add(getCaseFlowRecord(caseInfoRecord, TurnGoal.SHIFT_OUT, TurnType.ASSIST_EXPIRES, TurnProperty.ASSIST));
                        });
                        plcCaseInfoRecordMapper.updateAssistRecord(caseNumbers);
                        caseTurnRecordService.setCaseTurnInTimes(turnRecords);
                        plcCaseTurnRecordMapper.batchInsert(turnRecords);
                    }
                }
            }catch(Exception e){
                count += caseNumbers.size();
                log.error("协催催收资源清空失败：{}",e);
            }
        }
        arr[0] = Long.valueOf(caseNumberList.size());
        arr[1] = count;
        if( ResourceClearConstant.resourceMap.get(ResourceClearConstant.ASSIST_OVER_DATE)==null) {
            ResourceClearConstant.resourceMap.put(ResourceClearConstant.ASSIST_OVER_DATE, arr);
        }
    }

    public PlcCaseTurnRecord getCaseFlowRecord(PlcCaseInfoRecord caseInfoRecord, TurnGoal turnGoal , TurnType turnType, TurnProperty property){
        Date now = new Date();
        PlcCaseTurnRecord turnRecord = new PlcCaseTurnRecord();
        turnRecord.setCaseNumber(caseInfoRecord.getCaseNumber());
        turnRecord.setTurnGoal(turnGoal.name());
        turnRecord.setTurnType(turnType.name());
        turnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        turnRecord.setDeptId(caseInfoRecord.getAssistDeptId());
        turnRecord.setDeptName(caseInfoRecord.getAssistDeptName());
        turnRecord.setTurnProperty(property.name());
        turnRecord.setCurrentCollectorId(caseInfoRecord.getAssistCollectorId());
        turnRecord.setCurrentCollectorName(caseInfoRecord.getAssistCollectorRealName());
        turnRecord.setLeaveDueDate(caseInfoRecord.getAssistCaseExpireDate());
        turnRecord.setOperatorId(Constants.SYSTEM_ID);
        turnRecord.setOperatorRealName(Constants.SYSTEM_STR);
        turnRecord.setCaseTurnTime(now);
        turnRecord.setCreatedAt(now);
        turnRecord.setUpdatedAt(now);
        return turnRecord;
    }
}
