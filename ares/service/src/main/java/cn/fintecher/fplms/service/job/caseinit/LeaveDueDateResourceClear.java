package cn.fintecher.fplms.service.job.caseinit;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.utils.SplitIndexUtil;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.CaseTurnRecordService;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * 留案到期日催收资源清空
 */
@Service
public class LeaveDueDateResourceClear {
    protected final Logger logger = LoggerFactory.getLogger(LeaveDueDateResourceClear.class);
    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private CaseTurnRecordRepository turnRecordRepository;
    @Autowired
    private JdbcTempleteInParam jdbcTempleteInParam;

    @Autowired
    private CaseTurnRecordService caseTurnRecordService;

    public void initCaseInfoByRuleCode(){
        List<String> expireDate = caseInfoRecordRepository.findExpireDateIsOver();
        logger.info("开始执行案件留存到期日处理,开始时间:{},处理的数量:{}", LocalDateUtils.getDateStr(),expireDate.size());
        if(IterableUtils.isEmpty(expireDate)){
            return ;
        }
        updateCaseHandleByCaseInfoRecord(expireDate);
        logger.info("结束执行案件留存到期日处理,结束时间:{}", LocalDateUtils.getDateStr());
    }
    /**
     * 根据留存案件到期日数据进行初始化
     */
    public void updateCaseHandleByCaseInfoRecord(List<String> caseids) {
        List<List<String>> lists = SplitIndexUtil.groupListByQuantity(caseids, 2000);
        if(CollectionUtils.isEmpty(lists)){
            logger.error("根据留存案件到期日数据进行初始化拆分id后为空");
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
                            //主催id不为空，需记转出流水
                            if (caseInfoRecord.getCurrentCollectorId()!=null){
                                turnRecords.add(jdbcTempleteInParam.getCaseFlowRecord(caseInfoRecord, TurnGoal.SHIFT_OUT, TurnType.RETENTION_EXPIRES, TurnProperty.MAJOR));
                            }
                            //协催id不为空，需记转出流水
                            if (caseInfoRecord.getAssistCollectorId() != null) {
                                turnRecords.add(jdbcTempleteInParam.getCaseFlowRecord(caseInfoRecord, TurnGoal.SHIFT_OUT, TurnType.RETENTION_EXPIRES, TurnProperty.ASSIST));
                            }
                        });
                        caseInfoRepository.updateCaseInfoByCase(ids);
                        try {
                            caseInfoRecordRepository.clearRecordByCase(ids);
                        } catch (Exception e) {
                            logger.error("日切job案件留存到期日批量删除案件池表case_info_record数据失败",e);
                            ids.forEach(caseNumber -> {
                                logger.info("日切job案件留存到期日批量删除案件池表失败,转为单条删除,caseNumber={}",caseNumber);
                                caseInfoRecordRepository.clearRecordByCase(Collections.singletonList(caseNumber));
                            });
                        }
                        turnRecords.forEach(caseTurnRecord -> caseTurnRecordService.setCaseTurnInTime(caseTurnRecord));
                        turnRecordRepository.saveAll(turnRecords);
                    }
                }
            }catch(Exception e){
                count += ids.size();
                logger.error("根据案件的留存到日期清理案件失败",e);
            }
        }
        arr[0] = Long.valueOf(caseids.size());
        arr[1] = count;
        if( ResourceClearConstant.resourceMap.get(ResourceClearConstant.LEAVE_DUE_DATERE_SOURCE)==null) {
            ResourceClearConstant.resourceMap.put(ResourceClearConstant.LEAVE_DUE_DATERE_SOURCE, arr);
        }
    }
}
