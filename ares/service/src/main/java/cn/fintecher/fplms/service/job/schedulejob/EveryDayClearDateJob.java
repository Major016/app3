package cn.fintecher.fplms.service.job.schedulejob;

import cn.caijiajia.schedulerplus.client.*;
import cn.fintecher.fplms.service.job.caseinit.EverDayResourceClear;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

@Slf4j
@JobInfo(jobName = "everyDayClearDateJob")
@Service
public class EveryDayClearDateJob extends JobExecutor {

    @Autowired
    EverDayResourceClear everDayResourceClear;
    //无分片
    @Override
    public JobResult execute(String externalData) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        try {
            log.info("每日重置导入开始");
            everDayResourceClear.initTodayMoney();
        }catch (Exception e){
            log.error("每日重置导入开始失败{}",e.getMessage());
        }
        stopWatch.stop();
        log.info("每日重置导入结束,耗时：{} 秒", stopWatch.getTotalTimeSeconds());
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
