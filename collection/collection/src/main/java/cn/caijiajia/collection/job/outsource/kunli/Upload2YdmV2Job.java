package cn.caijiajia.collection.job.outsource.kunli;


import cn.caijiajia.collection.bo.CollectionTaskBatchProcessConf;
import cn.caijiajia.collection.bo.YdmTaskBatchBo;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.YdmParamConf;
import cn.caijiajia.collection.service.OutsourceBeforeService;
import cn.caijiajia.collection.service.pipeline.PipelineTaskService;
import cn.caijiajia.collection.service.pipeline.ydm.YdmTaskStartProcess;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 下午2:58
 * @Description: 上传案件信息到云电猫，v2版本
 */
@JobInfo
@Slf4j
public class Upload2YdmV2Job extends JobExecutor {

    @Autowired
    private PipelineTaskService pipelineTaskService;

    @Autowired
    private YdmTaskStartProcess ydmTaskStartProcess;

    @Autowired
    private Configs configs;

    @Autowired
    private OutsourceBeforeService outsourceBeforeService;

    @Override
    public JobResult execute(String externalData) {

        Date executeDate = new Date();
        if (StringUtils.isNotEmpty(externalData)) {
            executeDate = DateUtils.getExecuteDate(externalData, DateUtils.YMD_FORMATTER);
        }

        String dateStr = new DateTime(executeDate).toString(DateUtils.YMD);
        if(outsourceBeforeService.check(executeDate,CollectionTaskBatchProcessConf.TASK_NAME_V2)){
            log.warn("data not ready,taskName:{},date:{}",CollectionTaskBatchProcessConf.TASK_NAME_V2,DateUtils.convert2Str(new Date(),DateUtils.YMDHMS2));
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }

        List<YdmParamConf.YdmQueueConf> ydmConfList = configs.getYdmParam().getYdmConfList();

        for (YdmParamConf.YdmQueueConf ydmConf : ydmConfList) {
            if (ydmConf.isOpening()) {
                //任务id
                String serial = CollectionTaskBatchProcessConf.TASK_NAME_V2 + "_" + dateStr + "_" + ydmConf.getQueueId();

                log.info("YDM_PROCESS_V2-上传催收鲲鲤AI任务V2开始创建{}", serial);

                //任务参数
                YdmTaskBatchBo taskBo
                        = YdmTaskBatchBo.builder()
                        .executeDate(executeDate)
                        .ydmQueueConf(ydmConf)
                        .build();

                //开启流水连pipline第一个process
                pipelineTaskService.newPipelineTask(serial, CollectionTaskBatchProcessConf.TASK_NAME_V2, ydmTaskStartProcess, taskBo);
            }

        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
