package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.job.sync.SyncDataAbstractService;
import cn.caijiajia.aresplus.feignclient.AresPlusAiAssistFeignClient;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;

@JobInfo(jobName = "aiAssistStrategyJob")
@Slf4j
public class AiAssistStrategyJob extends JobExecutor {

    @Autowired
    private AresPlusAiAssistFeignClient aresPlusAiAssistFeignClient;
    @Override
    public JobResult execute(String externalData){
        JSONObject jsonObject = JSON.parseObject(externalData);
        String type = jsonObject.getString("type");
        if(!StringUtils.isEmpty(type)){
            aresPlusAiAssistFeignClient.taskDistribute(type);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }

}
