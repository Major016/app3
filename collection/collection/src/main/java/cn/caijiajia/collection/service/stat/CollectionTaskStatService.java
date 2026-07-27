package cn.caijiajia.collection.service.stat;

import cn.caijiajia.collection.amque.domain.TCollectionQueue;
import cn.caijiajia.collection.amque.domain.TCollectionQueueExample;
import cn.caijiajia.collection.amque.domain.TCollectionTask;
import cn.caijiajia.collection.amque.domain.TCollectionTaskExample;
import cn.caijiajia.collection.amque.mapper.TCollectionQueueMapper;
import cn.caijiajia.collection.amque.mapper.TCollectionTaskMapper;
import cn.caijiajia.collection.bo.stat.CollectionTaskStatBo;
import cn.caijiajia.collection.domain.CollectionTaskStat;
import cn.caijiajia.collection.mapper.ColOutsourceTaskMapper;
import cn.caijiajia.collection.mapper.CollectionTaskBatchMapper;
import cn.caijiajia.collection.mapper.CollectionTaskStatMapper;
import cn.caijiajia.collection.mapper.ReminderTaskBatchMapper;
import cn.caijiajia.collection.util.CommonUtils;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.base.Splitter;
import com.google.common.collect.Maps;
import com.google.common.primitives.Longs;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang.StringUtils;
import org.joda.time.LocalDate;
import org.joda.time.LocalDateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CollectionTaskStatService {

    @Autowired
    private TCollectionQueueMapper tCollectionQueueMapper;

    @Autowired
    private TCollectionTaskMapper tCollectionTaskMapper;

    @Autowired
    private CollectionTaskBatchMapper collectionTaskBatchMapper;

    @Autowired
    private CollectionTaskStatMapper statMapper;

    @Autowired
    private ReminderTaskBatchMapper reminderTaskBatchMapper;

    @Autowired
    private ColOutsourceTaskMapper outsourceTaskMapper;

    private ConcurrentMap<Long, TCollectionQueue> queuesMap;  // 催收队列表缓存

    /**
     * AI推送案件统计
     * 催收案件 & 提醒案件
     */
    public void doCollectionTaskStat() {

        Long startTime = System.currentTimeMillis();
        Integer insertCount = 0;
        queuesMap = getQueuesMap();
        List<CollectionTaskStat> collectionTaskStats = Lists.newArrayList();  // 待插入数据集
        String endHourTime = DateUtils.convert2Str(DateUtils.getHourTime(new java.util.Date(), 0, "="), DateUtils.YMDHMS2);
        String startHourTime = DateUtils.convert2Str(DateUtils.getHourTime(new java.util.Date(), 1, "-"), DateUtils.YMDHMS2);

        // 1. collectionTaskBatch 相关
        // 根据更新时间段获取批次号
        List<String> distCollectionBatchNos = collectionTaskBatchMapper.getDistBatchNosByTime(startHourTime, endHourTime);
        if (CollectionUtils.isNotEmpty(distCollectionBatchNos)) {
            // 根据批次号获取原始指标
            List<CollectionTaskStatBo> originalIndexes_collection = collectionTaskBatchMapper.getOriginalIndexByBatchNos(distCollectionBatchNos);

            // 获取当前小时段推送的各批次指标
            List<CollectionTaskStatBo> currentIndexes_collection = collectionTaskBatchMapper.getCurrentIndexByTime(startHourTime, endHourTime);

            // 根据批次号获取还款指标
            List<CollectionTaskStatBo> curRepayIndexes_collection = collectionTaskBatchMapper.getRepayIndexByBatchNos(startHourTime, endHourTime, distCollectionBatchNos, 0);
            List<CollectionTaskStatBo> wholeRepayIndexes_collection = collectionTaskBatchMapper.getRepayIndexByBatchNos(startHourTime, endHourTime, distCollectionBatchNos, 1);

            // 根据批次号获取待还金额
            List<CollectionTaskStatBo> currentReAmt_collection = collectionTaskBatchMapper.getCurrentReAmtByBatchNos(distCollectionBatchNos);

            // 根据批次号获取上次统计的待还金额
            List<CollectionTaskStatBo> lastRepayAmt_collection = statMapper.getLastRepayAmtByBatchNos(distCollectionBatchNos);

            collectionTaskStats = this.getTaskStatsIndex(collectionTaskStats, false, distCollectionBatchNos,
                    originalIndexes_collection, currentIndexes_collection, curRepayIndexes_collection, wholeRepayIndexes_collection, currentReAmt_collection, lastRepayAmt_collection);
        }

        // 2. reminderTaskBatch 相关
        List<String> distReminderBatchNos = reminderTaskBatchMapper.getDistBatchNosByTime(startHourTime, endHourTime);
        if (CollectionUtils.isNotEmpty(distReminderBatchNos)) {
            // 根据批次号获取原始指标
            List<CollectionTaskStatBo> originalIndexes_reminder = reminderTaskBatchMapper.getOriginalIndexByBatchNos(distReminderBatchNos);

            // 获取当前小时段推送的各批次指标
            List<CollectionTaskStatBo> currentIndexes_reminder = reminderTaskBatchMapper.getCurrentIndexByTime(startHourTime, endHourTime);

            // 根据批次号获取还款指标
            List<CollectionTaskStatBo> curRepayIndexes_reminder = reminderTaskBatchMapper.getRepayIndexByBatchNos(startHourTime, endHourTime, distReminderBatchNos, 0);
            List<CollectionTaskStatBo> wholeRepayIndexes_reminder = reminderTaskBatchMapper.getRepayIndexByBatchNos(startHourTime, endHourTime, distReminderBatchNos, 1);

            // 根据批次号获取待还金额
            List<CollectionTaskStatBo> currentReAmt_reminder = reminderTaskBatchMapper.getCurrentReAmtByBatchNos(distReminderBatchNos);

            // 根据批次号获取上次统计的待还金额
            List<CollectionTaskStatBo> lastRepayAmt_reminder = statMapper.getLastRepayAmtByBatchNos(distReminderBatchNos);

            collectionTaskStats = this.getTaskStatsIndex(collectionTaskStats, true, distReminderBatchNos,
                    originalIndexes_reminder, currentIndexes_reminder, curRepayIndexes_reminder, wholeRepayIndexes_reminder, currentReAmt_reminder, lastRepayAmt_reminder);
        }

        // 3. colOutsourceTask 相关
        List<String> distColBatchNos = outsourceTaskMapper.getDistBatchNosByTime(startHourTime, endHourTime);
        if (CollectionUtils.isNotEmpty(distColBatchNos)) {
            // 根据批次号获取原始指标
            List<CollectionTaskStatBo> originalIndexes_col = outsourceTaskMapper.getOriginalIndexByBatchNos(distColBatchNos);

            // 获取当前小时段推送的各批次指标
            List<CollectionTaskStatBo> currentIndexes_col = outsourceTaskMapper.getCurrentIndexByTime(startHourTime, endHourTime);

            // 根据批次号获取还款指标
            List<CollectionTaskStatBo> curRepayIndexes_col = outsourceTaskMapper.getRepayIndexByBatchNos(startHourTime, endHourTime, distColBatchNos, 0);
            List<CollectionTaskStatBo> wholeRepayIndexes_col = outsourceTaskMapper.getRepayIndexByBatchNos(startHourTime, endHourTime, distColBatchNos, 1);

            // 根据批次号获取待还金额
            List<CollectionTaskStatBo> currentReAmt_col = outsourceTaskMapper.getCurrentReAmtByBatchNos(distColBatchNos);

            // 根据批次号获取上次统计的待还金额
            List<CollectionTaskStatBo> lastRepayAmt_col = statMapper.getLastRepayAmtByBatchNos(distColBatchNos);

            collectionTaskStats = this.getTaskStatsIndex(collectionTaskStats, true, distColBatchNos,
                    originalIndexes_col, currentIndexes_col, curRepayIndexes_col, wholeRepayIndexes_col, currentReAmt_col, lastRepayAmt_col);
        }


        if (CollectionUtils.isNotEmpty(collectionTaskStats)) {
            insertCount = statMapper.insertList(collectionTaskStats);
        }
        queuesMap.clear();
        log.info("AI推送指标统计，本小时段共统计{}条数据, 耗时{}s", insertCount, (System.currentTimeMillis() - startTime) / 1000);
    }

    /**
     * 将查询结果添加到待插入数据集
     *
     * @param collectionTaskStats 待插入数据集
     * @param hasOutsourceId      是否是MO提醒案件的相关指标(目前AI推送的案件分为催收、提醒两种)
     * @param distinctBatchNos    去重后的批次号集合
     * @param originalIndexes     相关指标查询结果
     * @param currentIndexes      相关指标查询结果
     * @param curRepayIndexes        相关指标查询结果
     * @param currentReAmt        相关指标查询结果
     * @param lastRepayAmt        相关指标查询结果
     * @return collectionTaskStats
     */
    public List<CollectionTaskStat> getTaskStatsIndex(
            List<CollectionTaskStat> collectionTaskStats,
            boolean hasOutsourceId,
            List<String> distinctBatchNos,
            List<CollectionTaskStatBo> originalIndexes,
            List<CollectionTaskStatBo> currentIndexes,
            List<CollectionTaskStatBo> curRepayIndexes,
            List<CollectionTaskStatBo> wholeRepayIndexes,
            List<CollectionTaskStatBo> currentReAmt,
            List<CollectionTaskStatBo> lastRepayAmt
    ) {

        // list转map 确保list里的batch_no是去重过的
        Map<String, CollectionTaskStatBo> originalIndexMap = this.toMap(originalIndexes);
        Map<String, CollectionTaskStatBo> currentIndexMap = this.toMap(currentIndexes);
        Map<String, CollectionTaskStatBo> curRepayIndexMap = this.toMap(curRepayIndexes);
        Map<String, CollectionTaskStatBo> wholeRepayIndexMap = this.toMap(wholeRepayIndexes);
        Map<String, CollectionTaskStatBo> currentReAmtMap = this.toMap(currentReAmt);
        Map<String, CollectionTaskStatBo> lastReAmtMap = this.toMap(lastRepayAmt);

        // 根据批次号的某个collectionTaskId去 amque 查询queueId (每个批次的任务属于同一队列)
        Map<Long, Long> queueTasksMap = null;
        // 催收案件里没有queue_id相关字段需用collection_task_id去amque关联查询、M0提醒案件的outsourceId有相关队列信息
        if (!hasOutsourceId) {
            List<Long> collectionTaskIds = originalIndexes.stream()
                    .map(CollectionTaskStatBo::getTCollectionTaskId)
                    .collect(Collectors.toList());
            TCollectionTaskExample tCollectionTaskExample = new TCollectionTaskExample();
            tCollectionTaskExample.createCriteria().andIdIn(collectionTaskIds);
            List<TCollectionTask> tCollectionTasks = tCollectionTaskMapper.selectByExample(tCollectionTaskExample);
            queueTasksMap = new HashMap<>(tCollectionTasks.stream()
                    .collect(Collectors.toMap(TCollectionTask::getId, TCollectionTask::getQueueId)));
        }

        for (String batchNo : distinctBatchNos) {
            CollectionTaskStatBo originalIndexBo = originalIndexMap.get(batchNo);
            CollectionTaskStatBo currentIndexBo = currentIndexMap.get(batchNo);
            CollectionTaskStatBo curRepayIndexBo = curRepayIndexMap.get(batchNo);
            CollectionTaskStatBo wholeRepayIndexBo = wholeRepayIndexMap.get(batchNo);
            CollectionTaskStatBo currentReAmtBo = currentReAmtMap.get(batchNo);
            CollectionTaskStatBo lastReAmtBo = lastReAmtMap.get(batchNo);

            Date updateDate = Date.valueOf(java.time.LocalDate.now());
            BigDecimal hourTotalRepayAmount = lastReAmtMap.containsKey(batchNo) && lastReAmtBo.getIndexAmount() != null
                    ? lastReAmtBo.getIndexAmount().subtract(currentReAmtBo.getIndexAmount())    // 本段AI还款金额 (本时段起止时间点的【推送应还金额】之差)
                    : null;
            Long queueId;
            if (hasOutsourceId) {
                queueId = this.outsourceId2QueueId(originalIndexBo.getOutsourceId());
            } else {
                queueId = queueTasksMap.get(originalIndexBo.getTCollectionTaskId());
            }
            
            // 目前库表里的推送量即为推送成功的量
            collectionTaskStats.add(
                    CollectionTaskStat.builder()
                            .batchNo(batchNo)                // 批次号
                            .pushDate(originalIndexBo.getCreatedAt())              // 推送日期
                            .updateDate(updateDate)          // 更新日期
                            .queueName(queueId != null && queuesMap.containsKey(queueId)
                                    ? queuesMap.get(queueId).getQueueName() : null)  // 队列名
                            .dataType(null)                    // 数据类型
                            .hour(LocalDateTime.now().minusHours(1).getHourOfDay() + "~" + LocalDateTime.now().getHourOfDay())   // 小时段
                            .collectionDays(DateUtils.daysOfTwo(updateDate, originalIndexBo.getCreatedAt()) + 1)               // 催收天数
                            .originalTaskCount(originalIndexBo.getIndex1Count())                         // 原始数据量
                            .originalCustomersCount(originalIndexBo.getIndex2Count())                    // 原始客户数
                            .originalOverdueAmount(originalIndexBo.getIndexAmount())                     // 原始应还金额
                            .pushedTaskCount(currentIndexBo != null ? currentIndexBo.getIndex1Count() : 0)                            // 推送数据量
                            .pushedCustomersCount(currentIndexBo != null ? currentIndexBo.getIndex2Count() : 0)                       // 推送客户数
                            .pushedOverdueAmount(currentIndexBo != null ? currentIndexBo.getIndexAmount() : new BigDecimal("0.00"))                        // 推送应还金额
                            .pushedTaskRate(CommonUtils.rateCalculate(currentIndexBo != null ? currentIndexBo.getIndex1Count() : 0, originalIndexBo.getIndex1Count()))     // 数据推送比例
                            .pushedCustomerRate(CommonUtils.rateCalculate(currentIndexBo != null ? currentIndexBo.getIndex2Count() : 0, originalIndexBo.getIndex2Count())) // 客户推送比例
                            .pushedAmountRate(CommonUtils.rateCalculate(currentIndexBo != null ? currentIndexBo.getIndexAmount() : new BigDecimal("0.00"), originalIndexBo.getIndexAmount()))   // 金额推送比例
                            .repayTaskCount(curRepayIndexBo != null ? curRepayIndexBo.getIndex1Count() : 0)                     // AI还款记录数
                            .repayCustomerCount(curRepayIndexBo != null ? curRepayIndexBo.getIndex2Count() : 0)                 // AI还款客户数
                            .currentTotalRepayAmount(currentReAmtBo.getIndexAmount())          // 当前批次最新待还金额
                            .hourTotalRepayAmount(hourTotalRepayAmount)                        // 本段AI还款金额 (本时段起止时间点的【推送应还金额】之差)
                            .batchTotalRepayAmount(originalIndexBo.getIndexAmount().subtract(currentReAmtBo.getIndexAmount()))                    // AI还款金额 (本批次最早的【推送应还金额】- 本时段结束时的【推送应还金额】)
                            .repayTaskRate(CommonUtils.rateCalculate(curRepayIndexBo != null ? curRepayIndexBo.getIndex1Count() : 0, currentIndexBo != null ? currentIndexBo.getIndex1Count() : 0))             // AI还款率
                            .repayCustomerRate(CommonUtils.rateCalculate(curRepayIndexBo != null ? curRepayIndexBo.getIndex2Count() : 0, currentIndexBo != null ? currentIndexBo.getIndex2Count() : 0))         // AI客户还款率
                            .hourRepayAmountRate(CommonUtils.rateCalculate(hourTotalRepayAmount, lastReAmtBo != null ? lastReAmtBo.getIndexAmount() : null))                // 本段AI金额还款率
                            .batchRepayAmountRate(CommonUtils.rateCalculate(currentReAmtBo.getIndexAmount(), lastReAmtBo != null ? lastReAmtBo.getIndexAmount() : null))    // AI金额还款率 (本时段结束时的【推送应还金额】/本批次初始【推送应还金额】)
                            .overallRepayTaskRate(CommonUtils.rateCalculate(wholeRepayIndexBo != null ? wholeRepayIndexBo.getIndex1Count() : 0, originalIndexBo.getIndex1Count()))     // 整体还款率 (剩余应还金额为0的记录条数/【原始数据量】)
                            .overallRepayCustomerRate(CommonUtils.rateCalculate(wholeRepayIndexBo != null ? wholeRepayIndexBo.getIndex2Count() : 0, originalIndexBo.getIndex2Count()))     // 整体客户还款率 (剩余应还金额为0的客户数/【原始客户数】)
                            .overallRepayAmountRate(CommonUtils.rateCalculate(originalIndexBo.getIndexAmount().subtract(currentReAmtBo.getIndexAmount()), originalIndexBo.getIndexAmount())) // 整体金额还款率
                            .build());

        }
        return collectionTaskStats;

    }


    /**
     * 查询结果 list 转map  key : batchNo
     *
     * @param resultList
     * @return
     */
    public Map<String, CollectionTaskStatBo> toMap(List<CollectionTaskStatBo> resultList) {
        return new HashMap<>(resultList.stream()
                .collect(Collectors.toMap(CollectionTaskStatBo::getBatchNo, Function.identity())));
    }


    /**
     * outsourceId -> queueId
     *
     * @param outsourceId
     * @return queueId
     */
    public Long outsourceId2QueueId(String outsourceId) {
        if (StringUtils.isBlank(outsourceId)) {
            return null;
        }
        try {
            List<String> spiltList = Splitter.on("_").splitToList(outsourceId);
            return Longs.tryParse(spiltList.get(1));
        } catch (Exception e) {
            throw new CjjClientException(1025, "通过还款提醒outsourceId获取队列号异常 " + outsourceId);
        }
    }

    /**
     * 催收队列表缓存
     */
    protected synchronized ConcurrentMap<Long, TCollectionQueue> getQueuesMap() {
        if (queuesMap == null || queuesMap.isEmpty()) {
            log.info("初始化催收队列表缓存缓存");
            TCollectionQueueExample queueExample = new TCollectionQueueExample();
            queueExample.createCriteria();
            List<TCollectionQueue> queueList = tCollectionQueueMapper.selectByExample(queueExample);

            queuesMap = Maps.newConcurrentMap();
            for (TCollectionQueue each : queueList) {
                queuesMap.putIfAbsent(each.getId(), each);
            }
        }

        return queuesMap;
    }


}
