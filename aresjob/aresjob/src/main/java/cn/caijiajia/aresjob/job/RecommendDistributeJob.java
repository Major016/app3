package cn.caijiajia.aresjob.job;


import cn.caijiajia.aresjob.job.impl.RecommendDistributeScheduled;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

/**
 * 人案分案
 */
@Slf4j
@JobInfo(jobName = "recommendDistributeJob")
@Service
public class RecommendDistributeJob extends JobExecutor {

    @Autowired
    private RecommendDistributeScheduled recommendDistributeScheduled;

    @Override
    public JobResult execute(String externalData) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        try {
            log.info("智能推荐分案开始");
            recommendDistributeScheduled.distributeCaseByRuleCode();
        } catch (Exception e) {
            log.error("智能推荐分案失败", e);
        }
        stopWatch.stop();
        log.info("智能推荐分案结束,耗时：{} 秒", stopWatch.getTotalTimeSeconds());
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}