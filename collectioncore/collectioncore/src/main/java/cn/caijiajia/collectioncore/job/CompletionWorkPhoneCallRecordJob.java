package cn.caijiajia.collectioncore.job;


import cn.caijiajia.collectioncore.service.workphone.WorkPhoneCallRecordService;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author xiongzixuan
 */
@JobInfo
@Slf4j
public class CompletionWorkPhoneCallRecordJob extends JobExecutor {

    @Autowired
    private WorkPhoneCallRecordService workPhoneCallRecordService;

    @Override
    public JobResult execute(String externalData) {
        try {
           workPhoneCallRecordService.completionCallRecord(externalData);
        } catch (Exception e) {
            log.error("completionWorkPhoneCallRecordJob execute error", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
