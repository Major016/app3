package cn.caijiajia.collection.job.outsource.reminder;


import cn.caijiajia.collection.bo.CollectionTaskBatchProcessConf;
import cn.caijiajia.collection.bo.reminder.ReminderTaskBatchBo;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.ReminderTaskConf;
import cn.caijiajia.collection.service.OutsourceBeforeService;
import cn.caijiajia.collection.service.pipeline.PipelineTaskService;
import cn.caijiajia.collection.service.pipeline.repayment_reminder.ReminderStartProcess;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Iterator;
import java.util.Map;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 下午2:58
 * @Description: 上传案件信息到云电猫，v2版本
 */
@JobInfo
@Slf4j
public class ReminderUploadJob extends JobExecutor {

    @Autowired
    private PipelineTaskService pipelineTaskService;

    @Autowired
    private ReminderStartProcess reminderStartProcess;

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


        Map<String, ReminderTaskConf.OutSourceConf> outSourceConfMap = configs.getReminderTaskConf().getOutSourceConfMap();

        if (outSourceConfMap != null && outSourceConfMap.size() > 0) {
            Iterator<String> iterator = outSourceConfMap.keySet().iterator();
            while (iterator.hasNext()) {
                String key = iterator.next();
                ReminderTaskConf.OutSourceConf outSourceConf = outSourceConfMap.get(key);
                if (outSourceConf.isOpening()) {
                    String taskName = CollectionTaskBatchProcessConf.REMINDER_TASK_NAME + "_" + dateStr + "_" + outSourceConf.getQueueId();
                    if(StringUtils.equalsIgnoreCase(outSourceConf.getCaseSource(),"amque") && outsourceBeforeService.check(executeDate,taskName)){
                        log.warn("data not ready,taskName:{},date:{}",taskName,DateUtils.convert2Str(new Date(),DateUtils.YMDHMS2));
                        continue;
//                        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
                    }
                    if(StringUtils.equalsIgnoreCase(outSourceConf.getCaseSource(),"ares") && outsourceBeforeService.checkAres(executeDate,taskName)){
                        log.warn("ares data not ready,taskName:{},date:{}",taskName,DateUtils.convert2Str(new Date(),DateUtils.YMDHMS2));
                        continue;
//                        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
                    }
                    //任务id
                    String serial = CollectionTaskBatchProcessConf.REMINDER_TASK_NAME + "_" + dateStr + "_" + outSourceConf.getQueueId();

                    //任务参数
                    ReminderTaskBatchBo taskBo
                            = ReminderTaskBatchBo.builder()
                            .executeDate(executeDate)
                            .outSourceId(key)
                            .strategyCode(outSourceConf.getStrategyCode())
                            .ruleCodes(outSourceConf.getRuleCodes())
                            .caseSource(outSourceConf.getCaseSource())
                            .build();

                    //开启流水连pipline第一个process
                    try {
                        pipelineTaskService.newPipelineTask(serial, CollectionTaskBatchProcessConf.REMINDER_TASK_NAME + "_" + outSourceConf.getSourceId(), reminderStartProcess, taskBo);
                    } catch (Exception e) {
                        log.error("生成pipline任务异常：{}", JSONObject.toJSONString(outSourceConf), e);
                    }
                }

            }
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
