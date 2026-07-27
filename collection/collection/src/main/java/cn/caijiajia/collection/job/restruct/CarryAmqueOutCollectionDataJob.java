package cn.caijiajia.collection.job.restruct;

import cn.caijiajia.collection.service.restruct.GeneOutCollectionPushDataService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@JobInfo(jobName = "carryAmqueOutCollectionDataJob")
@Service
public class CarryAmqueOutCollectionDataJob extends JobExecutor {
//    @Autowired
//    private GeneOutCollectionPushDataService geneOutCollectionPushDataService;

    @Override
    public JobResult execute(String enterDateNum) {
//        geneOutCollectionPushDataService.carryAmqueOutCollectionData(enterDateNum);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
