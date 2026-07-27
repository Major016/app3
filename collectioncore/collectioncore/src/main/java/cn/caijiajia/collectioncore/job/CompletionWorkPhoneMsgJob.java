package cn.caijiajia.collectioncore.job;

import cn.caijiajia.collectioncore.service.workphone.WorkPhoneMsgRecordService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

@JobInfo(jobName = "completionWorkPhoneMsgJob")
@Slf4j
public class CompletionWorkPhoneMsgJob extends JobExecutor {

    @Resource
    private WorkPhoneMsgRecordService workPhoneMsgRecordService;

    @Override
    public JobResult execute(String externalData) {
        try {
            workPhoneMsgRecordService.completionWorkPhone();
        }catch(Exception e) {
            log.error("completionWorkPhoneMsgJob execute error", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
