package cn.caijiajia.collection.job;

import cn.caijiajia.collection.service.pipeline.PipelineTaskService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Created by jianghaibo on 2018/1/25.
 */
@JobInfo
public class PipelineRetryJob extends JobExecutor {

    @Autowired
    private PipelineTaskService pipelineTaskService;

    @Override
    public JobResult execute(String externalData) {
        if(StringUtils.isNotBlank(externalData) && externalData.contains("ares")){
            SimpleDateFormat sf = new SimpleDateFormat("yyyyMMdd");
            String format = sf.format(new Date());
            externalData = externalData.replace("ares",format);
        }
        pipelineTaskService.retryPipeline(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
