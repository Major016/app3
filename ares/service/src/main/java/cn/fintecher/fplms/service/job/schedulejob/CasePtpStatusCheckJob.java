package cn.fintecher.fplms.service.job.schedulejob;

import cn.caijiajia.schedulerplus.client.*;
import cn.fintecher.fplms.service.job.caseinit.CasePtpStatusCheck;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

@Slf4j
@JobInfo(jobName = "casePtpStatusCheckJob")
@Service
public class CasePtpStatusCheckJob extends JobExecutor {

    @Autowired
    private CasePtpStatusCheck casePtpStatusCheck;

    @Override
    public JobResult execute(String externalData) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        try {
            log.info("案件ptp状态检查job开始");
            casePtpStatusCheck.bpStatusCheck();
        } catch (Exception e) {
            log.error("案件ptp状态检查job异常", e);
        }
        stopWatch.stop();
        log.info("案件ptp状态检查job结束,耗时：{} 秒", stopWatch.getTotalTimeSeconds());
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
