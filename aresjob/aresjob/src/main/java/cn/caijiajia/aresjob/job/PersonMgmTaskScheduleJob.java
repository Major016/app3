package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.job.impl.PersonMgmTaskScheduleService;
import cn.caijiajia.schedulerplus.client.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/12
 */
@Slf4j
@JobInfo(jobName = "personMgmTaskScheduleJob")
@Service
public class PersonMgmTaskScheduleJob extends JobExecutor {
    @Autowired
    private PersonMgmTaskScheduleService personMgmTaskScheduleService;

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        try {
            personMgmTaskScheduleService.run(shardingContext);
        } catch (Exception e) {
            log.error("【PersonMgmTaskScheduleJob】personMgmTaskScheduleJob 执行异常,e:{}", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
