package cn.caijiajia.collection.service.pipeline.repayment_reminder;

import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collection.bo.reminder.ReminderTaskBatchBo;
import cn.caijiajia.collection.domain.ReminderTaskBatchExample;
import cn.caijiajia.collection.mapper.ReminderTaskBatchMapper;
import cn.caijiajia.collection.service.executor.reminder.ReminderTraTaskAmq2ColExecutor;
import cn.caijiajia.collection.service.executor.reminder.ReminderTraTaskAres2ColExecutor;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 下午3:14
 * @Description: 3、分页从amque迁移任务数据到collection中process
 */
@Component
@Slf4j
public class ReminderTraTaskAmq2ColProcess extends AbstractPipelineProcess {

    @Autowired
    ReminderUploadToOutProcess reminderUploadToOutProcess;

    @Autowired
    private BatchExecutorService batchService;

    @Autowired
    private ReminderTaskBatchMapper reminderTaskBatchMapper;

    @Autowired
    private ReminderTraTaskAmq2ColExecutor reminderTraTaskAmq2ColExecutor;
    @Autowired
    private ReminderTraTaskAres2ColExecutor reminderTraTaskAres2ColExecutor;

    @Override
    public ProcessResult process(ProcessParameter parameterMap) {

        //获取参数
        ReminderTaskBatchBo taskBatchBo = (ReminderTaskBatchBo) parameterMap.getRequestParam();
        if (taskBatchBo.getCaseSource().equals("amque")){
            batchService.execute(reminderTraTaskAmq2ColExecutor, taskBatchBo);
        }
        if (taskBatchBo.getCaseSource().equals("ares")){
            batchService.execute(reminderTraTaskAres2ColExecutor, taskBatchBo);
        }
        // 迁移amuqe数据到col
//
//        // 检查是否全部迁移完
//        ReminderTaskBatchExample example = new ReminderTaskBatchExample();
//        example.createCriteria()
//                .andBatchNoEqualTo(taskBatchBo.getBatchNo())
//                .andOutsourceIdEqualTo(taskBatchBo.getOutSourceId());
//        int i = reminderTaskBatchMapper.countByExample(example);
//
//        if (i != taskBatchBo.getCount()) {
//            throw new CjjServerException(1024, "M0提醒数据数据同步异常："+JSONObject.toJSONString(taskBatchBo)+"--"+i);
//        }

        return ProcessResult.builder()
                .nextProcess(reminderUploadToOutProcess)
                .processExecStatus(PipelineExecStatus.DONE)
                .build();
    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }
}
