package cn.caijiajia.collection.service.pipeline.ydm;

import cn.caijiajia.collection.bo.YdmTaskBatchBo;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.YdmParamConf;
import cn.caijiajia.collection.constant.outsourcing.SourceCodeEnum;
import cn.caijiajia.collection.service.batch.CollectionTaskBatchService;
import cn.caijiajia.collection.service.batch.TCollectionTaskService;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.loanutil.pipeline.*;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

import static cn.caijiajia.collection.service.pipeline.PipelineTaskService.FINAL_PROCESS_RESULT;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 下午3:14
 * @Description: 1、启动任务判断是否有数据需要推送云电猫process
 */
@Component
@Slf4j
public class YdmTaskStartProcess extends AbstractPipelineProcess {

    @Autowired
    GetBatchTokenProcess getBatchTokenProcess;

    @Autowired
    CollectionTaskBatchService collectionTaskBatchService;

    @Autowired
    private PipelineMapper pipelineMapper;

    @Autowired
    TCollectionTaskService tCollectionTaskService;
    @Autowired
    private Configs configs;

    @Override
    public ProcessResult process(ProcessParameter parameterMap) {

        YdmTaskBatchBo taskBo = (YdmTaskBatchBo) parameterMap.getRequestParam();
        YdmParamConf.YdmQueueConf ydmConf = taskBo.getYdmQueueConf();

        String startTime = ydmConf.getStartTime();
        // startTime 任务开始执行
        if (StringUtils.isNotEmpty(startTime)) {

                SimpleDateFormat sf = new SimpleDateFormat("HH:mm:ss");
            Date startDate = null;
            Date curTime = null;
            try {
                startDate = sf.parse(startTime);
                curTime = sf.parse(sf.format(new Date()));
            } catch (ParseException e) {
                throw new CjjServerException(1024, "上传鲲鲤催收数据到外包服务器异常："+JSONObject.toJSONString(taskBo), e);
            }

            // 过了时间，就不处理消息了，直接批处理
            long startDateLong = startDate.getTime();
            long curTimeLong = curTime.getTime();

            if (curTimeLong < startDateLong) {
                throw new CjjClientException(1025, "上传鲲鲤催收数据到外包服务器还未到时："+JSONObject.toJSONString(taskBo));
            }

        }

        Date startDate = new Date();

        int count = 0;
        Map<String, String> manualQueue = configs.getManualQueue();
        if(manualQueue.containsKey(String.valueOf(ydmConf.getQueueId()))){
            count = tCollectionTaskService.countC2OManualTaskByDate(SourceCodeEnum.KL.name());
        }else{
            count = tCollectionTaskService.countC2OTaskByDate(ydmConf.getQueueId());

        }


        taskBo.setCount(count);
        taskBo.setStartDate(startDate);
        pipelineMapper.updateTaskRequestParam(parameterMap.getPipelineTask().getSerial(), taskBo);

        if (count > 0) {
            return ProcessResult.builder()
                    .nextProcess(getBatchTokenProcess)
                    .processExecStatus(PipelineExecStatus.DONE)
                    .build();
        }

        return FINAL_PROCESS_RESULT;
    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }

}
