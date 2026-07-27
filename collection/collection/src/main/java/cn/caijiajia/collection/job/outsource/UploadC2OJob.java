package cn.caijiajia.collection.job.outsource;


import cn.caijiajia.collection.bo.CollectionTaskBatchProcessConf;
import cn.caijiajia.collection.bo.c2o.C2OTaskBatchBo;
import cn.caijiajia.collection.configuration.C2OParamConf;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.constant.AITaskTypeEnum;
import cn.caijiajia.collection.service.OutsourceBeforeService;
import cn.caijiajia.collection.service.pipeline.PipelineTaskService;
import cn.caijiajia.collection.service.pipeline.c2o.TaskStartProcess;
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
 * @Description: 上传案件信息到外包服务器
 */
@JobInfo
@Slf4j
public class UploadC2OJob extends JobExecutor {

    @Autowired
    private PipelineTaskService pipelineTaskService;

    @Autowired
    private TaskStartProcess taskStartProcess;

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
        Map<String, C2OParamConf.OutSourceConf> outSourceConfMap = configs.getC2OParamConf().getOutSourceConfMap();

        if (outSourceConfMap != null && outSourceConfMap.size() > 0) {
            Iterator<String> iterator = outSourceConfMap.keySet().iterator();
            while (iterator.hasNext()) {
                String key = iterator.next();
                C2OParamConf.OutSourceConf outSourceConf = outSourceConfMap.get(key);
                if (outSourceConf.isOpening()) {
                    String taskname = CollectionTaskBatchProcessConf.C2O_TASK_NAME + "_" + dateStr + "_" + outSourceConf.getQueueId();
                    if((AITaskTypeEnum.AICOOPERATE.name().equalsIgnoreCase(outSourceConf.getTaskType())) && StringUtils.equalsIgnoreCase(outSourceConf.getCaseSource(),"datahub") && outsourceBeforeService.checkAiCoroperate(executeDate,taskname,outSourceConf.getCallRound())){
                        log.warn("coroperate data not ready,taskName:{},date:{}",taskname,DateUtils.convert2Str(new Date(),DateUtils.YMDHMS2));
                        continue;
                    }
                    if((AITaskTypeEnum.AIASSIST.name().equalsIgnoreCase(outSourceConf.getTaskType())) && StringUtils.equalsIgnoreCase(outSourceConf.getCaseSource(),"datahub") && outsourceBeforeService.checkAiAssist(executeDate,taskname,outSourceConf.getCallRound())){
                        log.warn("assist data not ready,taskName:{},date:{}",taskname,DateUtils.convert2Str(new Date(),DateUtils.YMDHMS2));
                        continue;
                    }
                    if("kunli_0".equalsIgnoreCase(key) && outsourceBeforeService.checkManual(taskname)){
                        log.warn("offwork data not ready,taskName:{},date:{}",taskname,DateUtils.convert2Str(new Date(),DateUtils.YMDHMS2));
                        continue;
//                        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
                    }
                    if(StringUtils.equalsIgnoreCase(outSourceConf.getCaseSource(),"ares") && outsourceBeforeService.checkAres(executeDate,taskname)){
                        log.warn("ares data not ready,taskName:{},date:{}",taskname,DateUtils.convert2Str(new Date(),DateUtils.YMDHMS2));
                        continue;
//                        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
                    }
                    //任务id
                    String serial = CollectionTaskBatchProcessConf.C2O_TASK_NAME + "_" + dateStr + "_" + outSourceConf.getQueueId();

                    //任务参数
                    C2OTaskBatchBo taskBo
                            = C2OTaskBatchBo.builder()
                            .executeDate(executeDate)
                            .outSourceId(key)
                            .strategyCode(outSourceConf.getStrategyCode())
                            .ruleCodes(outSourceConf.getRuleCodes())
                            .caseSource(outSourceConf.getCaseSource())
                            .build();

                    //开启流水连pipline第一个process
                    try {
                        pipelineTaskService.newPipelineTask(serial, CollectionTaskBatchProcessConf.C2O_TASK_NAME + "_" + outSourceConf.getSourceId(), taskStartProcess, taskBo);
                    } catch (Exception e) {
                        log.error("生成pipline任务异常：{}", JSONObject.toJSONString(outSourceConf), e);
                    }
                }

            }
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
