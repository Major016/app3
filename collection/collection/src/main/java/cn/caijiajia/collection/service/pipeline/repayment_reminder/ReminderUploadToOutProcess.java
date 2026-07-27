package cn.caijiajia.collection.service.pipeline.repayment_reminder;

import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collection.bo.reminder.ReminderTaskBatchBo;
import cn.caijiajia.collection.common.constant.ReminderTaskStatusEnum;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.ReminderTaskConf;
import cn.caijiajia.collection.domain.ReminderTaskBatchExample;
import cn.caijiajia.collection.mapper.ReminderTaskBatchMapper;
import cn.caijiajia.collection.service.executor.reminder.ReminderTraAresData2OutExecutor;
import cn.caijiajia.collection.service.executor.reminder.ReminderTraData2OutExecutor;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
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

/**
 * @Auther: changyong
 * @Date: 2018/5/7 下午3:14
 * @Description: 4、上传案件信息到外包服务器process
 */
@Component
@Slf4j
public class ReminderUploadToOutProcess extends AbstractPipelineProcess {

    @Autowired
    ReminderUpdateToOutProcess reminderUpdateToOutProcess;

    @Autowired
    private ReminderTaskBatchMapper reminderTaskBatchMapper;

    @Autowired
    ReminderTraData2OutExecutor reminderTraData2OutExecutor;

    @Autowired
    private BatchExecutorService batchService;

    @Autowired
    private Configs configs;
    @Autowired
    private ReminderTraAresData2OutExecutor reminderTraAresData2OutExecutor;

    @Override
    public ProcessResult process(ProcessParameter parameterMap) {

        ReminderTaskBatchBo taskBatchBo = (ReminderTaskBatchBo) parameterMap.getRequestParam();

        // 到点了，就不处理消息了
        ReminderTaskConf.OutSourceConf outSourceConf = configs.getReminderTaskConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId());
        String stopMsgTimeStr = outSourceConf.getStopMsgTime();
        // 不为空，需要等待到stopMsgTimeStr时刻之后开始推送数据
        // 暂时只有M0的可以推送
        if (StringUtils.isNotEmpty(stopMsgTimeStr)) {
            SimpleDateFormat sf = new SimpleDateFormat("HH:mm:ss");
            try {
                Date stopMsgTime = sf.parse(stopMsgTimeStr);
                Date curTime = sf.parse(sf.format(new Date()));

                // 过了时间，就不处理消息了，直接批处理
                long stopMsgTimeLong = stopMsgTime.getTime();
                long curTimeLong = curTime.getTime();

                if (curTimeLong < stopMsgTimeLong) {
                    throw new CjjClientException(1025, "上传M0还款提醒数据到外包服务器还未到时："+JSONObject.toJSONString(taskBatchBo));
                }
            } catch (ParseException e) {
                throw new CjjServerException(1024, "上传M0还款提醒数据到外包服务器异常："+JSONObject.toJSONString(taskBatchBo), e);
            }

        }

        log.info("开始推送数据到外包还款提醒：{}", JSONObject.toJSONString(taskBatchBo));

        if (taskBatchBo.getCaseSource().equals("ares")){
            batchService.execute(reminderTraAresData2OutExecutor, taskBatchBo);
        }
        if (taskBatchBo.getCaseSource().equals("amque")){
            batchService.execute(reminderTraData2OutExecutor, taskBatchBo);
        }
        // 上传数据到外包服务器

        // 查询该批次所有状态，是否还有在INIT中的，有说明没上传完，抛异常
        ReminderTaskBatchExample example = new ReminderTaskBatchExample();
        example.createCriteria()
                .andBatchNoEqualTo(taskBatchBo.getBatchNo())
                .andStatusEqualTo(ReminderTaskStatusEnum.INIT.name())
                .andOutsourceIdEqualTo(taskBatchBo.getOutSourceId());

        int i = reminderTaskBatchMapper.countByExample(example);
        if (i > 0) {
            throw new CjjServerException(1024, "上传还款提醒数据到外包服务器异常："+JSONObject.toJSONString(taskBatchBo));
        }

        return ProcessResult.builder()
                .nextProcess(reminderUpdateToOutProcess)
                .processExecStatus(PipelineExecStatus.DONE)
                .build();
    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }
}
