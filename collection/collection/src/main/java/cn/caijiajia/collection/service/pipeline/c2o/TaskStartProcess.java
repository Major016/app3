package cn.caijiajia.collection.service.pipeline.c2o;

import cn.caijiajia.collection.bo.c2o.C2OTaskBatchBo;
import cn.caijiajia.collection.configuration.C2OParamConf;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.service.batch.ColOutsourceTaskService;
import cn.caijiajia.collection.service.batch.TCollectionTaskService;
import cn.caijiajia.collection.service.pipeline.c2o.outsource.AbstractOutSourceHandle;

import cn.caijiajia.loanutil.pipeline.*;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import static cn.caijiajia.collection.service.pipeline.PipelineTaskService.FINAL_PROCESS_RESULT;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 下午3:14
 * @Description: 1、启动任务判断是否有数据需要推送到外包服务器process
 */
@Component
@Slf4j
public class TaskStartProcess extends AbstractPipelineProcess {

    @Autowired
    BatchNoProcess batchNoProcess;

    @Autowired
    private PipelineMapper pipelineMapper;

    @Autowired
    ColOutsourceTaskService colOutsourceTaskService;

    @Autowired
    TCollectionTaskService tCollectionTaskService;

    @Autowired
    private Configs configs;

    @Autowired
    private ApplicationContext applicationContext;

    @Override
    public ProcessResult process(ProcessParameter parameterMap) {
        C2OTaskBatchBo taskBo = (C2OTaskBatchBo) parameterMap.getRequestParam();
        C2OParamConf.OutSourceConf outSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get(taskBo.getOutSourceId());

        String startTime = outSourceConf.getStartTime();

        if (!isArrivalTime(startTime)) {
            throw new CjjClientException(1025, "任务" + taskBo.getOutSourceId() + "，还未到时：" + JSONObject.toJSONString(taskBo));
        }

        AbstractOutSourceHandle outSourceHandle = (AbstractOutSourceHandle) applicationContext.getBean(outSourceConf.getClazz());
        int count = outSourceHandle.countC2OTask(taskBo, outSourceConf);

        taskBo.setCount(count);
        pipelineMapper.updateTaskRequestParam(parameterMap.getPipelineTask().getSerial(), taskBo);

        if (count > 0) {
            return ProcessResult.builder()
                    .nextProcess(batchNoProcess)
                    .processExecStatus(PipelineExecStatus.DONE)
                    .build();
        }

        // 排休经办手动抽数案件需轮询等待案件就绪
        if (!isArrivalTime(outSourceConf.getEndTime())) {
            throw new CjjClientException(1024, "任务轮巡-datahub案件池尚未准备好");
        }

        return FINAL_PROCESS_RESULT;
    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }


    /**
     * 判断任务是否到时
     * @param confTime
     * @return
     */
    public boolean isArrivalTime(String confTime) {
        if (StringUtils.isBlank(confTime)) {
            return true;
        }

        SimpleDateFormat sf = new SimpleDateFormat("HH:mm:ss");
        Date startDate = null;
        Date curTime = null;
        try {
            startDate = sf.parse(confTime);
            curTime = sf.parse(sf.format(new Date()));
        } catch (ParseException e) {
            throw new CjjClientException(1024, "任务开始时间处理异常：", e);
        }

        return curTime.getTime() > startDate.getTime();

    }

}
