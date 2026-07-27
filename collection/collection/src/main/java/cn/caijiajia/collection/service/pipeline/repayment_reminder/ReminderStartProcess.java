package cn.caijiajia.collection.service.pipeline.repayment_reminder;

import cn.caijiajia.collection.bo.reminder.ReminderTaskBatchBo;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.ReminderTaskConf;
import cn.caijiajia.collection.service.pipeline.repayment_reminder.outsource.AbstractReminderHandle;
import cn.caijiajia.loanutil.pipeline.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import static cn.caijiajia.collection.service.pipeline.PipelineTaskService.FINAL_PROCESS_RESULT;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 下午3:14
 * @Description: 1、启动任务判断是否有数据需要推送到外包服务器process
 */
@Component
@Slf4j
public class ReminderStartProcess extends AbstractPipelineProcess {

    @Autowired
    ReminderBatchNoProcess reminderBatchNoProcess;

    @Autowired
    private PipelineMapper pipelineMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private ApplicationContext applicationContext;

    @Override
    public ProcessResult process(ProcessParameter parameterMap) {
        ReminderTaskBatchBo taskBo = (ReminderTaskBatchBo) parameterMap.getRequestParam();
        ReminderTaskConf.OutSourceConf outSourceConf = configs.getReminderTaskConf().getOutSourceConfMap().get(taskBo.getOutSourceId());
        AbstractReminderHandle outSourceHandle = (AbstractReminderHandle) applicationContext.getBean(outSourceConf.getClazz());
        int count = outSourceHandle.countReminderTask(taskBo, outSourceConf);

        taskBo.setCount(count);
        pipelineMapper.updateTaskRequestParam(parameterMap.getPipelineTask().getSerial(), taskBo);

        if (count > 0) {
            return ProcessResult.builder()
                    .nextProcess(reminderBatchNoProcess)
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
