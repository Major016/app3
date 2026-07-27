package cn.caijiajia.collection.job.batch;

import cn.caijiajia.collection.configuration.BatchDataConfContext;
import cn.caijiajia.collection.service.batch.BatchData2AmqueServiceHandler;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@JobInfo(jobName = "data2AmqueJob")
public class Data2AmqueJob extends JobExecutor {

    @Autowired
    BatchData2AmqueServiceHandler batchData2AmqueService;

    @Override
    public JobResult execute(String externalData) {
        BatchDataConfContext batchDataConfContext = JSONObject.parseObject(externalData, BatchDataConfContext.class);
        batchData2AmqueService.loadData2Amque(batchDataConfContext);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
