package cn.fintecher.fplms.service.job;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.fintecher.fplms.service.service.PhoneCodeServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@JobInfo
@Component
public class MatchPhoneCodeJob extends JobExecutor {

    @Autowired
    private PhoneCodeServer phoneCodeServer;

    @Override
    public JobResult execute(String externalData) {
        phoneCodeServer.matchCaseInfoRecord();
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
