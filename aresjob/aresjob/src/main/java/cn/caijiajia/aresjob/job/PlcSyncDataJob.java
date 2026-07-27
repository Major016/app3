package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.ares.mapper.PlcSyncDataMapper;
import cn.caijiajia.aresjob.job.sync.SyncDataAbstractService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@JobInfo(jobName = "plcSyncDataJob")
@Slf4j
public class PlcSyncDataJob extends JobExecutor {
    @Autowired
    private PlcSyncDataMapper plcSyncDataMapper;
    @Autowired
    private CollectionServiceFactory collectionServiceFactory;
    @Override
    public JobResult execute(String externalData){
        JSONObject jsonObject = JSON.parseObject(externalData);
        String businessName = jsonObject.getString("businessName");
        SyncDataAbstractService service = collectionServiceFactory.getServiceByBusinessName(businessName);
        service.runJob(businessName);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}
