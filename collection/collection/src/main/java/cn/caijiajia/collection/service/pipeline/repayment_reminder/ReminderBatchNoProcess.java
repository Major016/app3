package cn.caijiajia.collection.service.pipeline.repayment_reminder;

import cn.caijiajia.collection.bo.reminder.ReminderTaskBatchBo;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.ReminderTaskConf;
import cn.caijiajia.collection.service.pipeline.repayment_reminder.outsource.AbstractReminderHandle;
import cn.caijiajia.loanutil.pipeline.*;
import com.google.common.base.Preconditions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 下午3:14
 * @Description: 2、生成批次号process
 *  有三方获取，或者自己生成
 */
@Component
@Slf4j
public class ReminderBatchNoProcess extends AbstractPipelineProcess {

    @Autowired
    ReminderTraTaskAmq2ColProcess reminderTraTaskAmq2ColProcess;

    @Autowired
    private PipelineMapper pipelineMapper;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private Configs configs;

    @Override
    public ProcessResult process(ProcessParameter parameterMap) {
        ReminderTaskBatchBo taskBatchBo = (ReminderTaskBatchBo) parameterMap.getRequestParam();
        ReminderTaskConf.OutSourceConf outSourceConf = configs.getReminderTaskConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId());
        AbstractReminderHandle reminderHandle = (AbstractReminderHandle) applicationContext.getBean(outSourceConf.getClazz());
        String batchNo = reminderHandle.getBatchNo(taskBatchBo);

        Preconditions.checkNotNull(batchNo);

        taskBatchBo.setBatchNo(batchNo);

        pipelineMapper.updateTaskRequestParam(parameterMap.getPipelineTask().getSerial(), taskBatchBo);

        return ProcessResult.builder()
                .nextProcess(reminderTraTaskAmq2ColProcess)
                .processExecStatus(PipelineExecStatus.DONE)
                .build();
    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }
}
