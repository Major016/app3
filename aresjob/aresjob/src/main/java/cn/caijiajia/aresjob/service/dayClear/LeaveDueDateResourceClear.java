package cn.caijiajia.aresjob.service.dayClear;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoRecord;
import cn.caijiajia.aresjob.ares.domain.PlcCaseTurnRecord;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoRecordMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseTurnRecordMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.constant.ResourceClearConstant;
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
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class LeaveDueDateResourceClear {

    @Autowired
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Autowired
    private RuleCodeResourceClearDate ruleCodeResourceClearDate;
    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Autowired
    private CaseTurnRecordService caseTurnRecordService;
    @Autowired
    private PlcCaseTurnRecordMapper plcCaseTurnRecordMapper;
    @Autowired
    private Configs configs;

    /**
     * 日切-电催主催到期回收
     */
    public void initCaseInfoByRuleCode() {
        List<String> caseNumberList = plcCaseInfoRecordMapper.findExpireDateIsOver();
        log.info("开始执行案件留存到期日处理,开始时间:{},处理的数量:{}", LocalDateUtils.getDateStr(),caseNumberList.size());
        if(IterableUtils.isEmpty(caseNumberList)){
            return ;
        }
        updateCaseHandleByCaseInfoRecord(caseNumberList);
        log.info("结束执行案件留存到期日处理,结束时间:{}", LocalDateUtils.getDateStr());
    }

    private void updateCaseHandleByCaseInfoRecord(List<String> caseNumberList) {
        int dayClearBatchMaxCount = configs.getDayClearBatchMaxCount();
        List<List<String>> lists = SplitIndexUtil.groupListByQuantity(caseNumberList, dayClearBatchMaxCount);
        if(CollectionUtils.isEmpty(lists)){
            log.error("根据留存案件到期日数据进行初始化拆分id后为空");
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
                            //主催id不为空，需记转出流水
                            if (caseInfoRecord.getCurrentCollectorId()!=null){
                                turnRecords.add(ruleCodeResourceClearDate.getCaseFlowRecord(caseInfoRecord, TurnGoal.SHIFT_OUT, TurnType.RETENTION_EXPIRES, TurnProperty.MAJOR));
                            }
                            //协催id不为空，需记转出流水
                            if (caseInfoRecord.getAssistCollectorId() != null) {
                                turnRecords.add(ruleCodeResourceClearDate.getCaseFlowRecord(caseInfoRecord, TurnGoal.SHIFT_OUT, TurnType.RETENTION_EXPIRES, TurnProperty.ASSIST));
                            }
                        });
                        plcCaseInfoMapper.updateCaseInfoByCase(caseNumbers);
                        try {
                            plcCaseInfoRecordMapper.clearRecordByCase(caseNumbers);
                        } catch (Exception e) {
                            log.error("日切job案件留存到期日批量删除案件池表case_info_record数据失败",e);
                            caseNumbers.forEach(caseNumber -> {
                                log.info("日切job案件留存到期日批量删除案件池表失败,转为单条删除,caseNumber={}",caseNumber);
                                plcCaseInfoRecordMapper.clearRecordByCase(Collections.singletonList(caseNumber));
                            });
                        }
                        caseTurnRecordService.setCaseTurnInTimes(turnRecords);
                        plcCaseTurnRecordMapper.batchInsert(turnRecords);
                    }
                }
            }catch(Exception e){
                count += caseNumbers.size();
                log.error("根据案件的留存到日期清理案件失败",e);
            }
        }
        arr[0] = Long.valueOf(caseNumberList.size());
        arr[1] = count;
        if( ResourceClearConstant.resourceMap.get(ResourceClearConstant.LEAVE_DUE_DATERE_SOURCE)==null) {
            ResourceClearConstant.resourceMap.put(ResourceClearConstant.LEAVE_DUE_DATERE_SOURCE, arr);
        }
    }
}
