package cn.caijiajia.collection.job;


import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collection.service.executor.BatchTransferBscoreExecutor;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@JobInfo
@Service
public class BsocreTransferJob extends JobExecutor {

    @Autowired
    private BatchExecutorService batchService;
    @Autowired
    private BatchTransferBscoreExecutor batchTransferBscoreExecutor;



    @Override
    public JobResult execute(String externalData) {
        batchService.execute(batchTransferBscoreExecutor, 0L);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
