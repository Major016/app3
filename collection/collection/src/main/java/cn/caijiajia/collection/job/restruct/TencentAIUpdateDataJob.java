package cn.caijiajia.collection.job.restruct;


import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@JobInfo(jobName = "tencentAIUpdateDataJob")
@Service
public class TencentAIUpdateDataJob extends JobExecutor {
//    @Autowired
//    private ExecOutCollectionPushDataService execOutCollectionPushDataService;

    @Override
    public JobResult execute(String enterDateNum) {
//        execOutCollectionPushDataService.execTencentUpdateData(enterDateNum);;
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
