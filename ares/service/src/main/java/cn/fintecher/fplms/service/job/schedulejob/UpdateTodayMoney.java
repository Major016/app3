package cn.fintecher.fplms.service.job.schedulejob;

import cn.caijiajia.schedulerplus.client.*;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.SplitIndexUtil;
import cn.fintecher.fplms.entity.domain.RepayResultRecord;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.constant.DayBatchImportConstant;
import cn.fintecher.fplms.service.job.caseinit.EverDayResourceClear;
import cn.fintecher.fplms.service.repository.BatchJobStatusRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.MedCaseInfoRepository;
import cn.fintecher.fplms.service.repository.RepayResultRecordRepository;
import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

/**
 * updateTodayMoneyJob
 */
@Slf4j
@JobInfo(jobName = "updateTodayMoneyJob")
@Service
public class UpdateTodayMoney extends JobExecutor {
    private static final Logger logger = LoggerFactory.getLogger(UpdateTodayMoney.class);
    @Autowired
    EverDayResourceClear everDayResourceClear;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private MedCaseInfoRepository medCaseInfoRepository;
    @Autowired
    private BatchJobStatusRepository batchJobStatusRepository;
    @Autowired
    private RepayResultRecordRepository repayResultRecordRepository;
    @Autowired
    private Configs configs;

    @Resource(name = "updateTodayMoneyExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Autowired
    private SwitchConfigs switchConfigs;
    // 无分片
    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        log.info("updateTodayMoney begin");
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        Integer running = batchJobStatusRepository.findCountByTypeAndStatus(DayBatchImportConstant.CASE_INFO_JOB, DayBatchImportConstant.RUN_ING);
        if (running == 0) {

            List<RepayResultRecord> list = repayResultRecordRepository.findAllByLimitNum(configs.getRepayResultLimitNum());
            if (CollectionUtils.isEmpty(list)) {
                logger.info("RepayResultRecord无记录");

                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }

            logger.info("开始更新今日还款金额");
            //根据casenum进行分组
            Map<String,List<RepayResultRecord>> stringListMap = list.stream().collect(Collectors.groupingBy(RepayResultRecord::getCaseNumber));
            if(switchConfigs.getUpdateTodayMoneySwitch()==0){
                CountDownLatch countDownLatch = new CountDownLatch(stringListMap.size());
                stringListMap.entrySet().stream().forEach(entry->{
                    threadPoolTaskExecutor.execute(()->{
                        updateTodayMoney(countDownLatch,entry.getKey(),entry.getValue());
                    });
                });
                try{
                    countDownLatch.await();
                }catch (InterruptedException e) {
                    logger.error("更新金额异常", e);
                }
            }else if(switchConfigs.getUpdateTodayMoneySwitch()==1){
                stringListMap.entrySet().stream().forEach(entry->{
                    updateTodayMoney(entry.getKey(),entry.getValue());
                });
            }

        }else{
            logger.info("CASE_INFO_JOB执行中");
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


    /**
     * 更新今天的还款记录。
     * 使用CountDownLatch来等待所有线程完成操作，确保数据的完整性。
     * 此方法用于在多线程环境下更新指定key的还款记录列表。
     *
     * @param countDownLatch 线程同步辅助类，用于等待所有线程完成操作。
     * @param key 指定的还款记录键，用于定位特定的还款记录列表。
     * @param records 还款记录列表，包含需要更新的还款结果记录。
     */
    public void updateTodayMoney(CountDownLatch countDownLatch,String key,List<RepayResultRecord> records){
        try{
            updateTodayMoney(key,records);
        }finally {
            countDownLatch.countDown();
        }

    }

    /**
     * 更新今天的还款记录。
     * 使用CountDownLatch来等待所有线程完成操作，确保数据的完整性。
     * 此方法用于在多线程环境下更新指定key的还款记录列表。
     *
     * @param key 指定的还款记录键，用于定位特定的还款记录列表。
     * @param records 还款记录列表，包含需要更新的还款结果记录。
     */
    public void updateTodayMoney(String key,List<RepayResultRecord> records){
        List<Long> reapyresultIds = records.stream().map(RepayResultRecord::getId).collect(Collectors.toList());
        BigDecimal sumMoney = records.stream().map(RepayResultRecord::getRepayAmount).reduce(BigDecimal.ZERO,BigDecimal::add);
        // 数禾Uid
        String uid = records.get(0).getUid();
        logger.info("开始累加当前还款金额caseNO为:{},金额为{},idsize:{}", key, sumMoney,reapyresultIds.size());
        BigDecimal beforeTodayMoney = caseInfoRepository.findTodayMoney(key);
        if (beforeTodayMoney == null) {
            beforeTodayMoney = BigDecimal.ZERO;
        }
        caseInfoRepository.updateTaDayMoneyByCaseNumber(sumMoney, key);
        // 调解租户案件更新
        this.tryUpdateTodayMoneyForMed(uid, sumMoney);
        BigDecimal afterTodayMoney = caseInfoRepository.findTodayMoney(key);
        if(afterTodayMoney == null&&DateUtil.thisHour(true)<8){
            logger.info("还款金额累加失败,案件状态非入催,caseNo为:{}", key);
        }else{
            List<List<Long>> lists = SplitIndexUtil.groupListByQuantity(reapyresultIds, 200);
            lists.forEach(ids->{
                repayResultRecordRepository.updateStatusByIds("1",ids);
            });
            logger.info("还款金额累加成功,caseNo为:{},累加前:{},累加后:{}", key, beforeTodayMoney, afterTodayMoney);
        }


    }

    /**
     * 更新当日还款金额-调解租户
     *
     * @param shuheUid 数禾Uid
     * @param incrementalAmount 增加金额
     */
    private void tryUpdateTodayMoneyForMed(String shuheUid, BigDecimal incrementalAmount) {
        try {
            // 查询渠道客户号
            List<String> medCaseNumberList = medCaseInfoRepository.findCaseNumberByCustNoAndChannel(shuheUid, Constants.CHANNEL_HB);
            if (CollectionUtils.isEmpty(medCaseNumberList)) {
                return;
            }
            // 调解案件更新
            caseInfoRepository.updateTaDayMoneyByCaseNumber(incrementalAmount, medCaseNumberList);
        } catch (Exception e) {
            log.error("shuheUid:{},incrementalAmount:{}", shuheUid, incrementalAmount, e);
        }
    }

}
