package cn.fintecher.fplms.service.job.caseinit;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.SplitIndexUtil;
import cn.fintecher.fplms.entity.domain.CaseInfoRecordJdbc;
import cn.fintecher.fplms.entity.domain.CaseTurnRecord;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseTurnRecordRepository;
import cn.fintecher.fplms.service.repository.DepartmentRepository;
import cn.fintecher.fplms.service.service.CaseTurnRecordService;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 协催到期催收资源清空
 */
@Service
public class AssistOverDateResourceClear {
    private static final Logger logger = LoggerFactory.getLogger(AssistOverDateResourceClear.class);
    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Autowired
    private CaseTurnRecordRepository turnRecordRepository;
    @Autowired
    private JdbcTempleteInParam jdbcTempleteInParam;

    @Autowired
    private CaseTurnRecordService caseTurnRecordService;

    public void initCaseInfoByRuleCode(){
        List<String> expireDate = caseInfoRecordRepository.findAssistExpireDateIsOver();
        logger.info("开始执行协催留存到期日处理,开始时间:{},处理的数量:{}", LocalDateUtils.getDateStr(),expireDate.size());
        if(IterableUtils.isEmpty(expireDate)){
            return ;
        }
        updateCaseHandleByCaseInfoRecord(expireDate);
        logger.info("结束执行协催留存到期日处理,开始时间:{}", LocalDateUtils.getDateStr());
    }
    /**
     * 根据留存案件到期日数据进行初始化
     */
    public void updateCaseHandleByCaseInfoRecord(List<String> caseids) {
        List<List<String>> lists = SplitIndexUtil.groupListByQuantity(caseids, 2000);
        if(CollectionUtils.isEmpty(lists)){
            logger.error("根据协催案件到期日数据进行初始化拆分id后为空");
            return;
        }
        Long [] arr = new Long[2];
        Long count = 0l;
        for (List<String> ids: lists){
            try {
                //查到相关需要清空的案件信息
                ArrayList<CaseTurnRecord> turnRecords = new ArrayList<>();
                if(!CollectionUtils.isEmpty(ids)) {
                    List<CaseInfoRecordJdbc> all = jdbcTempleteInParam.getCaseInfoRecordJdbcs(ids);
                    if (!CollectionUtils.isEmpty(all)) {
                        all.forEach(caseInfoRecord -> {
                            turnRecords.add(getCaseFlowRecord(caseInfoRecord, TurnGoal.SHIFT_OUT, TurnType.ASSIST_EXPIRES, TurnProperty.ASSIST));
                        });
                        caseInfoRecordRepository.updateAssistRecord(ids);
                        turnRecords.forEach(caseTurnRecord -> caseTurnRecordService.setCaseTurnInTime(caseTurnRecord));
                        turnRecordRepository.saveAll(turnRecords);
                    }
                }
            }catch(Exception e){
                count += ids.size();
                logger.error("协催催收资源清空失败：{}",e);
            }
        }
        arr[0] = Long.valueOf(caseids.size());
        arr[1] = count;
        if( ResourceClearConstant.resourceMap.get(ResourceClearConstant.ASSIST_OVER_DATE)==null) {
            ResourceClearConstant.resourceMap.put(ResourceClearConstant.ASSIST_OVER_DATE, arr);
        }
    }

    /**
     * 记录操作流水
     */
    public CaseTurnRecord getCaseFlowRecord(CaseInfoRecordJdbc caseInfoRecord, TurnGoal turnGoal , TurnType turnType, TurnProperty property){
        CaseTurnRecord turnRecord = new CaseTurnRecord();
        turnRecord.setCaseNumber(caseInfoRecord.getCaseNumber());
        turnRecord.setTurnGoal(turnGoal);
        turnRecord.setTurnType(turnType);
        turnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        turnRecord.setDeptId(caseInfoRecord.getAssistDeptId());
        turnRecord.setDeptName(caseInfoRecord.getAssistDeptName());
        turnRecord.setTurnProperty(property);
        turnRecord.setCurrentCollectorId(caseInfoRecord.getAssistCollectorId());
        turnRecord.setCurrentCollectorName(caseInfoRecord.getAssistCollectorRealName());
        turnRecord.setLeaveDueDate(caseInfoRecord.getAssistCaseExpireDate());
        turnRecord.setCaseTurnTime(new Date());
        turnRecord.setOperatorId(Constants.SYSTEM_ID);
        turnRecord.setOperatorRealName(Constants.SYSTEM_STR);
        turnRecord.setCreatedAt(new Date());
        turnRecord.setUpdatedAt(new Date());
        return turnRecord;
    }
}
