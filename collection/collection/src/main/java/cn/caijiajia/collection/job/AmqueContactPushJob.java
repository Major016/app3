package cn.caijiajia.collection.job;


import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collection.bo.CollectionTaskBatchProcessConf;
import cn.caijiajia.collection.service.OutsourceBeforeService;
import cn.caijiajia.collection.service.executor.collection.AmqueContactInfoExecutor;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Slf4j
@JobInfo(jobName = "amqueContactPushJob")
@Service
public class AmqueContactPushJob extends JobExecutor {

    @Autowired
    private BatchExecutorService batchService;
    @Autowired
    private AmqueContactInfoExecutor amqueContactInfoExecutor;
    @Autowired
    private OutsourceBeforeService outsourceBeforeService;



    @Override
    public JobResult execute(String externalData) {
        Date executeDate = new Date();
        if (StringUtils.isNotEmpty(externalData)) {
            executeDate = DateUtils.getExecuteDate(externalData, DateUtils.YMD_FORMATTER);
        }
        if(!outsourceBeforeService.isAmqueDataReady(executeDate)){
            log.warn("推送amque联系人信息到奥创任务未准备好");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        log.info("推送amque联系人信息到奥创任务开始");
        String date = DateUtils.convert2Str(executeDate, DateUtils.YMD);
        batchService.execute(amqueContactInfoExecutor, date);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
