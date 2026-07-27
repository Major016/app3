package cn.caijiajia.collectioncore.job;

import cn.caijiajia.collectioncore.service.workphone.WorkPhoneMsgRecordService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

@JobInfo(jobName = "completionWorkPhoneMsgRecordJob")
@Slf4j
public class CompletionWorkPhoneMsgRecordJob extends JobExecutor {

    @Resource
    private WorkPhoneMsgRecordService workPhoneMsgRecordService;

    @Override
    public JobResult execute(String externalData) {
        try {
            workPhoneMsgRecordService.completionCallRecord();
         }catch(Exception e) {
            log.error("completionWorkPhoneMsgRecordJob execute error", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
