package cn.fintecher.fplms.service.job;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.fintecher.fplms.service.service.HeccCallDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 话务数据拉取
 *
 * @ClassName HeccCallRecordJob
 * @Author liuyafei
 * @Date 2025/7/7 19:43
 * @Version 1.0
 */
@Slf4j
@JobInfo(jobName = "heccCallRecordJob")
public class HeccCallRecordJob  extends JobExecutor {


    @Autowired
    private HeccCallDataService heccCallDataService;

    /**
     * execute
     *
     * @param externalData externalData
     * @return data
     */
    @Override
    public JobResult execute(String externalData){
        log.info("话务数据拉取任务开始执行");
        heccCallDataService.pullCallRecord(externalData);
        log.info("话务数据拉取任务执行结束");
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
