package cn.caijiajia.collectionengine.job;

import cn.caijiajia.collectionengine.common.constant.JobStatusEnum;
import cn.caijiajia.collectionengine.domain.collectionengine.RecommendCaseInfoExample;
import cn.caijiajia.collectionengine.domain.collectionengine.RecommendScoreInfoExample;
import cn.caijiajia.collectionengine.mapper.collectionengine.RecommendCaseInfoMapper;
import cn.caijiajia.collectionengine.mapper.collectionengine.RecommendScoreInfoMapper;
import cn.caijiajia.collectionengine.service.BatchJobStatusService;
import cn.caijiajia.collectionengine.service.DataHubService;
import cn.caijiajia.collectionengine.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.util.Date;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import static cn.caijiajia.collectionengine.common.constant.JobTypeEnum.RECOMMEND_DAILY_CLEAR_JOB;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/12/30
 */
@Slf4j
@JobInfo(jobName = "recommendDailyClearJob")
public class RecommendDailyClearJob extends JobExecutor {
    @Autowired
    private BatchJobStatusService batchJobStatusService;
    @Resource(name = "taskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Resource
    private RecommendCaseInfoMapper recommendCaseInfoMapper;
    @Resource
    private RecommendScoreInfoMapper recommendScoreInfoMapper;
    @Override
    public JobResult execute(String externalData) {
        //externalData 不为空时，为需要清除的具体时间yyyy-MM-dd HH:mm:ss
        Date timeAtStartOfDay = DateUtils.getTimeAtStartOfDay(DateTime.now().minusDays(-1).toDate());
        Date clearEndTime = timeAtStartOfDay;
        if(StringUtils.isNotBlank(externalData)){
            Date date = DateUtils.parseDateTime(externalData, DateUtils.YMDHMS2);
            clearEndTime=date;
        }
        String batchNo =DataHubService.generateBatchNo(clearEndTime);

        // 判断是否在处理中或已完成,处理中或已完成则直接返回
        if (!batchJobStatusService.jobCanStart(batchNo, RECOMMEND_DAILY_CLEAR_JOB.name())) {
            log.info("【RecommendDailyClearJob】jobType:{} batchNo: {} job状态已完成 不可以运行", RECOMMEND_DAILY_CLEAR_JOB.name(), batchNo);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }

        RecommendCaseInfoExample recommendCaseInfoExample = new RecommendCaseInfoExample();
        recommendCaseInfoExample.createCriteria()
                .andCreatedAtLessThan(clearEndTime);
        int countRecommendCaseInfoNeedClear = recommendCaseInfoMapper.countByExample(recommendCaseInfoExample);
        log.info("【RecommendDailyClearJob】删除recommend_case_info开始 时间:{} 数量：{}",clearEndTime,countRecommendCaseInfoNeedClear);
        RecommendScoreInfoExample recommendScoreInfoExample = new RecommendScoreInfoExample();
        recommendScoreInfoExample.createCriteria()
                .andCreatedAtLessThan(clearEndTime);
        int countRecommendScoreInfoNeedClear = recommendScoreInfoMapper.countByExample(recommendScoreInfoExample);
        int total = countRecommendCaseInfoNeedClear + countRecommendScoreInfoNeedClear;
        //开始删除跑批
        batchJobStatusService.updateBatchJobStatus(batchNo, RECOMMEND_DAILY_CLEAR_JOB.name(), JobStatusEnum.RUNNING, total, 0, 0);
        AtomicInteger successTotal = new AtomicInteger(0);
        CountDownLatch countDownLatch = new CountDownLatch(2);
        threadPoolTaskExecutor.execute(()->{
            try {
                log.info("【RecommendDailyClearJob】删除recommend_case_info开始");
                int recommendCaseInfoDeleteCount = recommendCaseInfoMapper.deleteByExample(recommendCaseInfoExample);
                successTotal.addAndGet(recommendCaseInfoDeleteCount);
                log.info("【RecommendDailyClearJob】删除recommend_case_info结束,删除数：{}",recommendCaseInfoDeleteCount);
            }catch (Exception e) {
                log.error("【RecommendDailyClearJob】删除recommend_case_info: {} ",  e.getMessage());
            } finally {
                countDownLatch.countDown();
            }
        });
        log.info("【RecommendDailyClearJob】删除recommend_score_info开始 时间:{} 数量：{}",clearEndTime,countRecommendScoreInfoNeedClear);
        threadPoolTaskExecutor.execute(()->{
            try {
                log.info("【RecommendDailyClearJob】删除recommend_score_info开始");
                int recommendScoreInfoDeleteCount = recommendScoreInfoMapper.deleteByExample(recommendScoreInfoExample);
                successTotal.addAndGet(recommendScoreInfoDeleteCount);
                log.info("【RecommendDailyClearJob】删除recommend_score_info结束,删除数：{}",recommendScoreInfoDeleteCount);
            }catch (Exception e) {
                log.error("【RecommendDailyClearJob】删除recommend_score_info异常: {} ", e.getMessage());
            } finally {
                countDownLatch.countDown();
            }
        });

        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            log.error("【RecommendDailyClearJob】删除线程异常{}",e.getMessage());
        }
        log.info("【RecommendDailyClearJob】删除线程完成");
        // 将job状态改为完成
        batchJobStatusService.updateBatchJobStatus(batchNo, RECOMMEND_DAILY_CLEAR_JOB.name(), JobStatusEnum.DONE, total, successTotal.get(), total-successTotal.get());
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}
