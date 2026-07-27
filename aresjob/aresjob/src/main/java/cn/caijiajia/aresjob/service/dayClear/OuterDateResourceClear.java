package cn.caijiajia.aresjob.service.dayClear;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoRecord;
import cn.caijiajia.aresjob.ares.domain.PlcCaseTurnRecord;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoRecordMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseTurnRecordMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcOutSourceCustomerMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.constant.ResourceClearConstant;
import cn.caijiajia.aresjob.enums.*;
import cn.caijiajia.aresjob.job.impl.RuleCodeResourceClearDate;
import cn.caijiajia.aresjob.service.CaseTurnRecordService;
import cn.caijiajia.aresjob.util.LocalDateUtils;
import cn.caijiajia.aresjob.util.SplitIndexUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;

@Service
@Slf4j
public class OuterDateResourceClear {

    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Autowired
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Autowired
    private RuleCodeResourceClearDate ruleCodeResourceClearDate;
    @Autowired
    private CaseTurnRecordService caseTurnRecordService;
    @Autowired
    private PlcCaseTurnRecordMapper plcCaseTurnRecordMapper;
    @Autowired
    private PlcOutSourceCustomerMapper plcOutSourceCustomerMapper;
    @Autowired
    private Configs configs;


    /**
     * 日切-委外主催到期回收
     */
    public void initOuterDateOver() {
        List<String> caseNumbersList = plcCaseInfoMapper.findExpireDateIs();
        if(IterableUtils.isEmpty(caseNumbersList)){
            return ;
        }
        log.info("清除委外到期的案件，开始时间：{},数据量：{}", LocalDateUtils.getDateStr(),caseNumbersList.size());
        updateCaseHandleByCaseInfoRecord(caseNumbersList);
        log.info("完成清除委外到期的案件,结束时间：{}",LocalDateUtils.getDateStr());
    }

    private void updateCaseHandleByCaseInfoRecord(List<String> caseNumbersList) {
        int dayClearBatchMaxCount = configs.getDayClearBatchMaxCount();
        List<List<String>> lists = SplitIndexUtil.groupListByQuantity(caseNumbersList, dayClearBatchMaxCount);
        if(CollectionUtils.isEmpty(lists)){
            log.error("根据委外留存案件到期日数据进行初始化拆分case_number后为空");
            return;
        }
        Long [] arr = new Long[2];
        Long count = 0l;
        for (List<String> caseNumbers: lists) {
            try {
                //查到相关需要清空的案件信息
                ArrayList<PlcCaseTurnRecord> turnRecords = new ArrayList<>();
                if (!CollectionUtils.isEmpty(caseNumbers)) {
                    List<PlcCaseInfoRecord> all = plcCaseInfoRecordMapper.findByCaseNumberList(caseNumbers);
                    if (!CollectionUtils.isEmpty(all)) {
                        all.forEach(caseInfoRecord -> {
                            if (caseInfoRecord.getCurrentCollectorId()!=null){
                                turnRecords.add(ruleCodeResourceClearDate.getCaseFlowRecord(caseInfoRecord, TurnGoal.SHIFT_OUT, TurnType.OUTER_AUTO_RECYCLING, TurnProperty.MAJOR));
                            }
                            if (caseInfoRecord.getCurrentDeptId() != null && StringUtils.equals(caseInfoRecord.getRuleCategory() ,RuleCategory.OUTER.name())){
                                caseInfoRecord.setCurrentCollectorId(null);
                                caseInfoRecord.setCurrentCollectorRealName(null);
                                turnRecords.add(ruleCodeResourceClearDate.getCaseFlowRecord(caseInfoRecord, TurnGoal.SHIFT_OUT, TurnType.OUTER_AUTO_RECYCLING, TurnProperty.MAJOR));
                            }
                            if (caseInfoRecord.getAssistCollectorId() != null) {
                                turnRecords.add(ruleCodeResourceClearDate.getCaseFlowRecord(caseInfoRecord, TurnGoal.SHIFT_OUT, TurnType.OUTER_AUTO_RECYCLING, TurnProperty.ASSIST));
                            }
                        });
                        try {
                            plcCaseInfoRecordMapper.clearRecordByCase(caseNumbers);
                        } catch (Exception e) {
                            log.error("委外清空批量删除案件池表case_info_record数据失败",e);
                            caseNumbers.forEach(caseNumber -> {
                                log.info("委外清空job批量删除案件池表失败,转为单条删除,caseNumber={}",caseNumber);
                                plcCaseInfoRecordMapper.clearRecordByCase(Collections.singletonList(caseNumber));
                            });
                        }
                        //批量插入构建信息
                        caseTurnRecordService.setCaseTurnInTimes(turnRecords);
                        plcCaseTurnRecordMapper.batchInsert(turnRecords);
                    }
                    //委外到期,操作plc_case_info对应的字段
                    plcCaseInfoMapper.updateOuter(caseNumbers);
                    plcOutSourceCustomerMapper.updatedCustomerStatus(OutCustomerStatus.RECOVERED.name(),caseNumbers);
                }
            } catch (Exception e) {
                count += caseNumbers.size();
                log.error("委外资源清空失败", e);
            }
        }
        arr[0] = Long.valueOf(caseNumbersList.size());
        arr[1] = count;
        if( ResourceClearConstant.resourceMap.get(ResourceClearConstant.OUTER_DATE_RESOURCE)==null) {
            ResourceClearConstant.resourceMap.put(ResourceClearConstant.OUTER_DATE_RESOURCE, arr);
        }
    }




}
