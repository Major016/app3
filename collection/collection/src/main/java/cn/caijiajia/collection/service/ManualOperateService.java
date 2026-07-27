package cn.caijiajia.collection.service;

import cn.caijiajia.collection.bo.CollectionTaskBatchProcessConf;
import cn.caijiajia.collection.bo.YdmTaskBatchBo;
import cn.caijiajia.collection.bo.c2o.C2OTaskBatchBo;
import cn.caijiajia.collection.bo.reminder.ReminderTaskBatchBo;
import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.collection.configuration.C2OParamConf;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.YdmParamConf;
import cn.caijiajia.collection.domain.PipelineProcess;
import cn.caijiajia.collection.domain.PipelineProcessExample;
import cn.caijiajia.collection.domain.PipelineTask;
import cn.caijiajia.collection.domain.PipelineTaskExample;
import cn.caijiajia.collection.mapper.PipelineProcessMapper;
import cn.caijiajia.collection.mapper.PipelineTaskMapper;
import cn.caijiajia.collection.service.pipeline.PipelineTaskService;
import cn.caijiajia.collection.service.pipeline.c2o.TaskStartProcess;
import cn.caijiajia.collection.service.pipeline.repayment_reminder.ReminderStartProcess;
import cn.caijiajia.collection.service.pipeline.ydm.YdmTaskStartProcess;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.util.DateUtil.now;

@Service
@Slf4j
public class ManualOperateService {

    @Autowired
    private PipelineProcessMapper pipelineProcessMapper;

    @Autowired
    private PipelineTaskMapper pipelineTaskMapper;

    @Autowired
    private PipelineTaskService pipelineTaskService;

    @Autowired
    private TaskStartProcess taskStartProcess;

    @Autowired
    private ReminderStartProcess reminderStartProcess;

    @Autowired
    private YdmTaskStartProcess ydmTaskStartProcess;

    @Autowired
    private Configs configs;

    public void manualUpload(String queueId) {
        if(!queueId.startsWith("ares")){
            //添加手动操作队列限制
            check(queueId);
        }else{
            //队列和规则码映射
            Map<String, String> ruleCodeQueueMap = configs.getRuleCodeQueueMap();
            queueId = ruleCodeQueueMap.get(queueId);
        }
        //查询匹配队列pipeline数据
        PipelineTaskExample pipelineTaskExample = new PipelineTaskExample();
        pipelineTaskExample.createCriteria().andSerialLike("%\\_" + queueId).
                andCreatedAtBetween(DateUtils.getTimeAtStartOfDay(now()), DateUtils.getTimeAtEndOfDay(now()));
        pipelineTaskExample.setOrderByClause("created_at desc limit 1");
        List<PipelineTask> pipelineTaskList = pipelineTaskMapper.selectByExampleWithBLOBs(pipelineTaskExample);
        Map<String, String> outSourceConfMapping = configs.getOutSourceManualQueueMap();

        String dateStr = new DateTime().toString(DateUtils.YMD);
        String serial = CollectionTaskBatchProcessConf.TASK_NAME_V2 + "_" + dateStr + "_" + queueId;
        if(CollectionTaskBatchProcessConf.C2O_TASK_NAME.equals(outSourceConfMapping.get(queueId))){
            serial = CollectionTaskBatchProcessConf.C2O_TASK_NAME + "_" + dateStr + "_" + queueId;
        }
        if(CollectionTaskBatchProcessConf.REMINDER_TASK_NAME.equals(outSourceConfMapping.get(queueId))){
            serial = CollectionTaskBatchProcessConf.REMINDER_TASK_NAME + "_" + dateStr + "_" + queueId;
        }

        if (CollectionUtils.isNotEmpty(pipelineTaskList)) {
            //修改pipelinetask状态，保留pipeline_process起始节点，删除其余记录
            PipelineTask pipelineTask = pipelineTaskList.get(0);
            //更新pipeline_task状态
            pipelineTask.setExecStatus(PipelineExecStatus.PAUSED.name());
            pipelineTaskMapper.updateByPrimaryKey(pipelineTask);
            //更新pipiline_process起始状态，删除其余状态记录
            PipelineProcessExample pipelineProcessExample = new PipelineProcessExample();
            pipelineProcessExample.createCriteria().andTaskSerialEqualTo(pipelineTask.getSerial()).andOrderEqualTo(0).
                    andCreatedAtBetween(DateUtils.getTimeAtStartOfDay(now()), DateUtils.getTimeAtEndOfDay(now()));
            PipelineProcess record = new PipelineProcess();
            record.setExecStatus(PipelineExecStatus.PAUSED.name());
            pipelineProcessMapper.updateByExampleSelective(record, pipelineProcessExample);
            PipelineProcessExample pipelineProcessExample2 = new PipelineProcessExample();
            pipelineProcessExample2.createCriteria().andTaskSerialEqualTo(pipelineTask.getSerial()).
                    andOrderGreaterThanOrEqualTo(1).
                    andCreatedAtBetween(DateUtils.getTimeAtStartOfDay(now()), DateUtils.getTimeAtEndOfDay(now()));
            pipelineProcessMapper.deleteByExample(pipelineProcessExample2);
            serial = pipelineTask.getSerial();
        }
        //增加催收类和提醒类配置项，通过配置项中队列号，匹配相应的outsourceid，不做手动拼接
        Map<String, String> outSourceIdMapping = configs.getOutSourceIdMapping();
        //催收类
        if (serial.startsWith("C2O")) {
            String dataStr = serial.substring(17, 25);
            String taskName = CollectionTaskBatchProcessConf.C2O_TASK_NAME + "_" + dateStr + "_" + queueId;
            Date executeDate = DateUtils.getExecuteDate(dataStr, DateUtils.YMD_FORMATTER);
            C2OTaskBatchBo taskBo
                    = C2OTaskBatchBo.builder()
                    .executeDate(executeDate)
                    .outSourceId(outSourceIdMapping.get(queueId))
                    .build();
            try {
                pipelineTaskService.startPipelineTask(serial, taskName, taskStartProcess, taskBo);
            } catch (Exception e) {
                log.error("生成pipline任务异常：{}", JSONObject.toJSONString(taskBo), e);
            }
        }
        //提醒类
        if (serial.startsWith("REMINDER")) {
            String dataStr = serial.substring(19, 27);
            String taskName = CollectionTaskBatchProcessConf.REMINDER_TASK_NAME + "_" + dateStr + "_" + queueId;
            Date executeDate = DateUtils.getExecuteDate(dataStr, DateUtils.YMD_FORMATTER);
            ReminderTaskBatchBo taskBo
                    = ReminderTaskBatchBo.builder()
                    .executeDate(executeDate)
                    .outSourceId(outSourceIdMapping.get(queueId))
                    .build();

            //开启流水连pipline第一个process
            try {
                pipelineTaskService.startPipelineTask(serial, taskName, reminderStartProcess, taskBo);
            } catch (Exception e) {
                log.error("生成pipline任务异常：{}", JSONObject.toJSONString(taskBo), e);
            }
        }
        //鲲鲤
        if (serial.startsWith("YDM")) {
            String dataStr = serial.substring(15, 23);
            Date executeDate = DateUtils.getExecuteDate(dataStr, DateUtils.YMD_FORMATTER);
            List<YdmParamConf.YdmQueueConf> ydmConfList = configs.getYdmParam().getYdmConfList();
            String queue = queueId;
            YdmParamConf.YdmQueueConf ydmConf = ydmConfList.stream().filter(y -> String.valueOf(y.getQueueId()).equals(queue)).collect(Collectors.toList()).get(0);
            YdmTaskBatchBo taskBo
                    = YdmTaskBatchBo.builder()
                    .executeDate(executeDate)
                    .ydmQueueConf(ydmConf)
                    .build();

            //开启流水连pipline第一个process
            try {
                pipelineTaskService.startPipelineTask(serial, CollectionTaskBatchProcessConf.TASK_NAME_V2, ydmTaskStartProcess, taskBo);
            } catch (Exception e) {
                log.error("生成pipline任务异常：{}", JSONObject.toJSONString(taskBo), e);
            }
        }


    }

    private void check(String queueId) {
        Map<String, String> outSourceConfMapping = configs.getOutSourceManualQueueMap();
        if(outSourceConfMapping.get(queueId) == null){
            log.warn("补偿推送不支持当前队列，queueId：{}", queueId);
            throw new CjjServerException(ErrorResponseConstants.DATA_INVALID_CODE, ErrorResponseConstants.DATA_INVALID_MESSAGE);
        }

    }

}