package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.service.model.SyncBaseDataModel;
import cn.fintecher.fplms.service.repository.*;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.IterableUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StopWatch;

import java.util.*;
import java.util.concurrent.CompletableFuture;


@Service
public class DecisionEngineService extends BaseService {

    private static final Logger logger = LoggerFactory.getLogger(DecisionEngineService.class);

    @Autowired
    private OutsourceSyncService outsourceSyncService;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Autowired
    private DecisionEnginePushRecordRepository enginePushRecordRepository;
    @Autowired
    private QueueRepository queueRepository;
    @Autowired
    private CaseTurnRecordRepository caseTurnRecordRepository;
    @Autowired
    private CaseApplyRecordService caseApplyRecordService;

    @Autowired
    private CaseTurnRecordService caseTurnRecordService;


    public void repeatHandle() {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        logger.info("模拟决策引擎重组分案开始");
        List<CaseInfoRecord> delCaseInfoRecords = new ArrayList<>();
        List<String> caseNumbers = new ArrayList<>();
        caseApplyRecordService.autoReject(caseNumbers,"0");
        caseInfoRecordRepository.deleteAll(delCaseInfoRecords);
        //同步外包重组信息
        outsourceSyncService.dataDelete(caseNumbers);
        stopWatch.stop();
        logger.info("模拟决策引擎重组分案结束,耗时：{} 秒", stopWatch.getTotalTimeSeconds());
    }

    public void handle(Map<String, Personal> personalMap) {
        StopWatch stopWatch = new StopWatch();
        try {
            stopWatch.start();
            logger.info("决策引擎跑批开始");
            if (personalMap.isEmpty()) {
                logger.info("未查到客户信息，决策引擎跑批结束");
                return;
            }
            Map<String, RuleCode> queueMap = getQueueMap();
            if (queueMap.isEmpty()) {
                logger.info("未查到队列信息，决策引擎跑批结束");
                return;
            }
            SyncBaseDataModel syncBaseDataModel = createDataModel();
            syncBaseDataModel.setAllPersonalMap(personalMap);
            syncBaseDataModel.setPreEnginePushRecordMap(getPreRecordMap());
            syncBaseDataModel.setQueueMap(queueMap);
            syncBaseDataModel.setCaseNumbers(new ArrayList<>());
            List<CompletableFuture<String>> taskList = new ArrayList<>();

            for (CompletableFuture<String> future : taskList) {
                future.get();
            }
            //清理重组案件caseinforecord
            if (!CollectionUtils.isEmpty(syncBaseDataModel.getCaseInfoRecordSet())) {
                caseInfoRecordRepository.deleteAll(syncBaseDataModel.getCaseInfoRecordSet());
            }
            if (!CollectionUtils.isEmpty(syncBaseDataModel.getCaseInfoSet())) {
                caseInfoRepository.saveAll(syncBaseDataModel.getCaseInfoSet());
            }
            if (!CollectionUtils.isEmpty(syncBaseDataModel.getEnginePushRecordSet())) {
                //清除当天已生成记录
                clearTodayPushRecord();
                enginePushRecordRepository.saveAll(syncBaseDataModel.getEnginePushRecordSet());
            }
            if (!CollectionUtils.isEmpty(syncBaseDataModel.getCaseTurnRecordSet())) {
                Set<CaseTurnRecord> caseTurnRecordSet = syncBaseDataModel.getCaseTurnRecordSet();
                caseTurnRecordSet.forEach(caseTurnRecord -> caseTurnRecordService.setCaseTurnInTime(caseTurnRecord));
                caseTurnRecordRepository.saveAll(caseTurnRecordSet);
            }
            if (!CollectionUtils.isEmpty(syncBaseDataModel.getCaseNumbers())) {
                //同步外包重组信息
                outsourceSyncService.dataDelete(syncBaseDataModel.getCaseNumbers());
            }
            stopWatch.stop();
        } catch (Exception e) {
            e.printStackTrace();
        }
        logger.info("决策引擎跑批结束,耗时：{} 秒", stopWatch.getTotalTimeSeconds());
    }

    /**
     * 获取plc_queue通道表信息所有数据
     * @return queueCode为Key, Queue对象为Value
     */
    private Map<String, RuleCode> getQueueMap() {
        Map<String, RuleCode> queueMap = new HashMap<>();
        queueRepository.findAll().forEach(e -> {
            if (!queueMap.containsKey(e.getRuleCode())) {
                queueMap.put(e.getRuleCode(), e);
            }
        });
        return queueMap;
    }

    /**
     * 获取前一天决策推送记录
     *
     * @return
     */
    private Map<String, DecisionEnginePushRecord> getPreRecordMap() {
        //前一天日期
        Date preDate = ZwDateUtil.getPlusDate(-1);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QDecisionEnginePushRecord.decisionEnginePushRecord.caseNumber.isNotNull());
        booleanBuilder.and(QDecisionEnginePushRecord.decisionEnginePushRecord.date.eq(preDate));
        Iterable<DecisionEnginePushRecord> recordIterable = enginePushRecordRepository.findAll(booleanBuilder);
        Map<String, DecisionEnginePushRecord> enginePushRecordMap = new HashMap<>();
        recordIterable.forEach(e -> {
            if (!enginePushRecordMap.containsKey(e.getCaseNumber())) {
                enginePushRecordMap.put(e.getCaseNumber(), e);
            }
        });
        return enginePushRecordMap;
    }

    /**
     * 清除当天已接收决策引擎推送记录
     */
    private void clearTodayPushRecord() {
        Date currentDate = ZwDateUtil.getNowDate();
        Iterable<DecisionEnginePushRecord> iterable = enginePushRecordRepository.findAll(QDecisionEnginePushRecord.decisionEnginePushRecord
                .date.eq(currentDate));
        List<DecisionEnginePushRecord> list = IterableUtils.toList(iterable);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        enginePushRecordRepository.deleteAll(list);
    }

}
