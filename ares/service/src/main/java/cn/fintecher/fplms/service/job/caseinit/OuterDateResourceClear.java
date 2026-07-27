package cn.fintecher.fplms.service.job.caseinit;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.utils.SplitIndexUtil;
import cn.fintecher.fplms.entity.domain.CaseInfoRecordJdbc;
import cn.fintecher.fplms.entity.domain.CaseTurnRecord;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.CaseTurnRecordRepository;
import cn.fintecher.fplms.service.repository.OutSourceCustomerRepository;
import cn.fintecher.fplms.service.service.CaseTurnRecordService;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 委外到期日催收资源清空
 */
@Service
public class OuterDateResourceClear {
    protected final Logger logger = LoggerFactory.getLogger(OuterDateResourceClear.class);
    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private CaseTurnRecordRepository turnRecordRepository;
    @Autowired
    private JdbcTempleteInParam jdbcTempleteInParam;
    @Autowired
    private OutSourceCustomerRepository outSourceCustomerRepository;

    @Autowired
    private CaseTurnRecordService caseTurnRecordService;

    public void initOuterDateOver(){
        List<String> expireDate = caseInfoRecordRepository.findExpireDateIs();
        if(IterableUtils.isEmpty(expireDate)){
            return ;
        }
        logger.info("清除委外到期的案件，开始时间：{},数据量：{}", LocalDateUtils.getDateStr(),expireDate.size());
        updateCaseHandleByCaseInfoRecord(expireDate);
        logger.info("完成清除委外到期的案件,结束时间：{}",LocalDateUtils.getDateStr());
    }
    /**
     * 根据留存案件到期日数据进行初始化
     */
    public void updateCaseHandleByCaseInfoRecord(List<String> caseids) {
        List<List<String>> lists = SplitIndexUtil.groupListByQuantity(caseids, 2000);
        if(CollectionUtils.isEmpty(lists)){
            logger.error("根据委外留存案件到期日数据进行初始化拆分case_number后为空");
            return;
        }
        Long [] arr = new Long[2];
        Long count = 0l;
        for (List<String> ids: lists) {
            try {
                //查到相关需要清空的案件信息
                ArrayList<CaseTurnRecord> turnRecords = new ArrayList<>();
                if (!CollectionUtils.isEmpty(ids)) {
                    List<CaseInfoRecordJdbc> all = jdbcTempleteInParam.getCaseInfoRecordJdbcs(ids);
                    if (!CollectionUtils.isEmpty(all)) {
                        all.forEach(caseInfoRecord -> {
                            if (caseInfoRecord.getCurrentCollectorId()!=null){
                                turnRecords.add(jdbcTempleteInParam.getCaseFlowRecord(caseInfoRecord, TurnGoal.SHIFT_OUT, TurnType.OUTER_AUTO_RECYCLING, TurnProperty.MAJOR));
                            }
                            if (caseInfoRecord.getDeptId() != null && caseInfoRecord.getRuleCategory() == RuleCategory.OUTER){
                                caseInfoRecord.setCurrentCollectorId(null);
                                caseInfoRecord.setCurrentCollectorRealName(null);
                                turnRecords.add(jdbcTempleteInParam.getCaseFlowRecord(caseInfoRecord, TurnGoal.SHIFT_OUT, TurnType.OUTER_AUTO_RECYCLING, TurnProperty.MAJOR));
                            }
                            if (caseInfoRecord.getAssistCollectorId() != null) {
                                turnRecords.add(jdbcTempleteInParam.getCaseFlowRecord(caseInfoRecord, TurnGoal.SHIFT_OUT, TurnType.OUTER_AUTO_RECYCLING, TurnProperty.ASSIST));
                            }
                        });
                        try {
                            caseInfoRecordRepository.clearRecordByCase(ids);
                        } catch (Exception e) {
                            logger.error("委外清空批量删除案件池表case_info_record数据失败",e);
                            ids.forEach(caseNumber -> {
                                logger.info("委外清空job批量删除案件池表失败,转为单条删除,caseNumber={}",caseNumber);
                                caseInfoRecordRepository.clearRecordByCase(Collections.singletonList(caseNumber));
                            });
                        }
                        turnRecords.forEach(caseTurnRecord -> caseTurnRecordService.setCaseTurnInTime(caseTurnRecord));
                        turnRecordRepository.saveAll(turnRecords);
                    }
                    //委外到期,操作plc_case_info对应的字段
                    caseInfoRepository.updateOuter(ids);
                    outSourceCustomerRepository.updatedCustomerStatus(OutCustomerStatus.RECOVERED.toString(),ids);
                }
            } catch (Exception e) {
                count += ids.size();
                logger.error("委外资源清空失败", e);
            }
        }
        arr[0] = Long.valueOf(caseids.size());
        arr[1] = count;
        if( ResourceClearConstant.resourceMap.get(ResourceClearConstant.OUTER_DATE_RESOURCE)==null) {
            ResourceClearConstant.resourceMap.put(ResourceClearConstant.OUTER_DATE_RESOURCE, arr);
        }
    }

}
