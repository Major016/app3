package cn.fintecher.fplms.service.job;

import cn.caijiajia.schedulerplus.client.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

/**
 * 预测外呼剩余名单数量检查
 */
@Slf4j
@JobInfo(jobName = "forecastSurplusQueryJob")
@Service
public class ForecastSurplusQueryJob extends JobExecutor {

    @Autowired
    private ForecastDistributeScheduled forecastDistributeScheduled;

    @Override
    public JobResult execute(String externalData) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        try {
            log.info("预测外呼剩余名单量查询开始");
            forecastDistributeScheduled.surplusQuery();
        } catch (Exception e) {
            log.error("预测外呼剩余名单量查询失败", e);
        }
        stopWatch.stop();
        log.info("预测外呼剩余名单量查询结束,耗时：{} 秒", stopWatch.getTotalTimeSeconds());
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
