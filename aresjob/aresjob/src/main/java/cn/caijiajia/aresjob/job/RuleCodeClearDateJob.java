package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatus;
import cn.caijiajia.aresjob.ares.domain.PlcDayJobLog;
import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcDayJobLogMapper;
import cn.caijiajia.aresjob.constant.ResourceClearConstant;
import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.enums.CollectionJobStatusEnum;
import cn.caijiajia.aresjob.service.dayClear.AssistOverDateResourceClear;
import cn.caijiajia.aresjob.service.dayClear.LeaveDueDateResourceClear;
import cn.caijiajia.aresjob.service.dayClear.OuterDateResourceClear;
import cn.caijiajia.aresjob.service.dayClear.StopOverDueResourceClearDate;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.aresjob.util.LocalDateUtils;
import cn.caijiajia.aresjob.util.ZwDateUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StopWatch;

import java.util.Date;
import java.util.Map;

@JobInfo(jobName = "everyDayClearResourceJob")
@Slf4j
public class RuleCodeClearDateJob extends JobExecutor {

    @Autowired
    private StopOverDueResourceClearDate stopOverDueResourceClearDate;
    @Autowired
    private PlcDayJobLogMapper plcDayJobLogMapper;
    @Autowired
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;
    @Autowired
    private LeaveDueDateResourceClear leaveDueDateResourceClear;
    @Autowired
    private AssistOverDateResourceClear assistOverDateResourceClear;
    @Autowired
    private OuterDateResourceClear outerDateResourceClear;


    @Override
    public JobResult execute(String externalData) {
        String dateClearBatchNo = ZwDateUtil.getDate();
        String batchNo = BatchNoUtil.getSimpleBatchNo();
        //月切执行状态
        String resouceClearStatus = plcBatchJobStatusMapper.findStatus(batchNo, CollectionJobEnum.RULE_CODE_RESOURCE_CLEAR_JOB.name());
        //日切执行状态
        String dayClearJobStatus=plcBatchJobStatusMapper.findStatus(dateClearBatchNo,CollectionJobEnum.DAY_CLEAR_JOB.name());
        if(!CollectionJobStatusEnum.DONE.name().equals(resouceClearStatus)
                || CollectionJobStatusEnum.DONE.name().equals(dayClearJobStatus)
                || CollectionJobStatusEnum.RUN_ING.name().equals(dayClearJobStatus)){
            log.info("月切未完成或日切已完成或日切执行中");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        try {
            log.info("日切开始时间:{}",LocalDateUtils.getDateStr());
            Map<String,Long[]> resourceMap = ResourceClearConstant.resourceMap;
            resourceMap.clear();
            plcBatchJobStatusMapper.insert(getJobStatus(0L, CollectionJobStatusEnum.RUN_ING.name(), dateClearBatchNo, CollectionJobEnum.DAY_CLEAR_JOB.name()));

            //案件停催解除
            stopOverDueResourceClearDate.initCaseInfoByStopDate();
            //电话停催解除
            stopOverDueResourceClearDate.initPhoneExpireDateIsOver();
            //短信停催解除
            stopOverDueResourceClearDate.initSmsExpireDateIsOver();
            //电催主催到期回收
            leaveDueDateResourceClear.initCaseInfoByRuleCode();
            //电催协催到期回收
            assistOverDateResourceClear.initCaseInfoByRuleCode();
            //委外主催到期回收
            outerDateResourceClear.initOuterDateOver();

            plcBatchJobStatusMapper.updateDoneAndCount(0L,dateClearBatchNo,CollectionJobEnum.DAY_CLEAR_JOB.name());
            saveJobLog(dateClearBatchNo);
        }catch (Exception e){
            log.error("日切失败",e);
        }
        stopWatch.stop();
        log.info("日切结束时间:{}", LocalDateUtils.getDateStr());
        log.info("日切job结束,耗时：{} 秒", stopWatch.getTotalTimeSeconds());
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    public PlcBatchJobStatus getJobStatus(Long count, String status, String batchNo, String jobType){
        PlcBatchJobStatus batchJobStatus = new PlcBatchJobStatus();
        batchJobStatus.setStatus(status);
        batchJobStatus.setBatchNo(batchNo);
        batchJobStatus.setJobType(jobType);
        batchJobStatus.setCompleteCount(count);
        batchJobStatus.setDay(new Date());
        batchJobStatus.setCreatedAt(new Date());
        batchJobStatus.setUpdatedAt(new Date());
        return batchJobStatus;
    }

    public void saveJobLog(String batchNo){
        Date begin =plcBatchJobStatusMapper.findBeginDateByType(batchNo,CollectionJobEnum.DAY_CLEAR_JOB.name());
        if(begin==null){
            log.info("未查到类型：{},批次号：{}的开始时间");
            return;
        }
        Date date = new Date();
        PlcDayJobLog dayJobLog = new PlcDayJobLog();
        dayJobLog.setBatchNo(batchNo);
        dayJobLog.setJobName(CollectionJobEnum.DAY_CLEAR_JOB.name());
        dayJobLog.setBeginTime(begin);
        dayJobLog.setCreatedAt(date);
        dayJobLog.setEndTime(date);
        dayJobLog.setRunJobStatus("0");
        dayJobLog.setUpdatedAt(date);
        dayJobLog.setRunDuration(LocalDateUtils.getTime(String.valueOf((date.getTime() - begin.getTime()) / 1000)));
        Map<String,Long[]> resourceMap = ResourceClearConstant.resourceMap;
        Gson gson = new Gson();
        dayJobLog.setRunJobLog(gson.toJson(resourceMap));
        plcDayJobLogMapper.insert(dayJobLog);
    }

}
