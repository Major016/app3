package cn.caijiajia.collection.service.pipeline.repayment_reminder;

import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collection.bo.reminder.ReminderTaskBatchBo;
import cn.caijiajia.collection.common.constant.ReminderTaskStatusEnum;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.domain.ReminderTaskBatchExample;
import cn.caijiajia.collection.mapper.ReminderTaskBatchMapper;
import cn.caijiajia.collection.service.executor.reminder.ReminderUpdateCol2OutsourceExecutor;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 下午3:14
 * @Description: 5、更新案件信息到外包服务器process（包含过期停催）
 */
@Component
@Slf4j
public class ReminderUpdateToOutProcess extends AbstractPipelineProcess {

    @Autowired
    ReminderFinishProcess reminderFinishProcess;

    @Autowired
    private BatchExecutorService batchService;

    @Autowired
    ReminderUpdateCol2OutsourceExecutor reminderUpdateCol2OutsourceExecutor;

    @Autowired
    private ReminderTaskBatchMapper reminderTaskBatchMapper;
    @Autowired
    private Configs configs;

    @Override
    public ProcessResult process(ProcessParameter parameterMap) {

        //获取参数
        ReminderTaskBatchBo taskBatchBo = (ReminderTaskBatchBo) parameterMap.getRequestParam();

        log.info("开始更新数据到外包还款提醒服务器：{}", JSONObject.toJSONString(taskBatchBo));

        Integer endHour = Integer.valueOf(String.valueOf(configs.getReminderTaskConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId()).getEndTime()));
        Date date = new Date();
        Calendar instance = Calendar.getInstance();
        instance.setTime(date);
        int curHour = instance.get(Calendar.HOUR_OF_DAY);
        if(curHour > endHour){
            return ProcessResult.builder()
                    .nextProcess(reminderFinishProcess)
                    .processExecStatus(PipelineExecStatus.DONE)
                    .build();
        }
        batchService.execute(reminderUpdateCol2OutsourceExecutor, taskBatchBo);

        // 查询该批次还有未处理完成的案件没
        //查询部分还款的和刚上传的
        List<String> status = new ArrayList<>();
        status.add(ReminderTaskStatusEnum.UPDATE_CASE.name());
        status.add(ReminderTaskStatusEnum.UPLOADED.name());
        status.add(ReminderTaskStatusEnum.UPDATE_CASE_PART_TRADE.name());
        ReminderTaskBatchExample example = new ReminderTaskBatchExample();
        example.createCriteria()
                .andBatchNoEqualTo(taskBatchBo.getBatchNo())
                .andStatusIn(status)
                .andOutsourceIdEqualTo(taskBatchBo.getOutSourceId());
        int i = reminderTaskBatchMapper.countByExample(example);

        if (i > 0) {
            return ProcessResult.builder()
                    .processExecStatus(PipelineExecStatus.PAUSED)
                    .build();
        }

        return ProcessResult.builder()
                .nextProcess(reminderFinishProcess)
                .processExecStatus(PipelineExecStatus.DONE)
                .build();
    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }
}
