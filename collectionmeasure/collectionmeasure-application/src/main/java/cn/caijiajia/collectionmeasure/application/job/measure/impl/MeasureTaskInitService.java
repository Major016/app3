package cn.caijiajia.collectionmeasure.application.job.measure.impl;

import cn.caijiajia.collectionmeasure.application.job.AbstractJobHandler;
import cn.caijiajia.collectionmeasure.application.job.context.JobContext;
import cn.caijiajia.collectionmeasure.application.service.measure.MeasureTaskService;
import cn.caijiajia.collectionmeasure.application.utils.BatchNoUtil;
import cn.caijiajia.collectionmeasure.application.utils.DateUtils;
import cn.caijiajia.collectionmeasure.application.utils.NewDateUtil;
import cn.caijiajia.collectionmeasure.application.utils.StringConvertUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.*;
import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasurePlanDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasurePlanTaskDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlan;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanExample;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanTask;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * 方案实跑任务初始化
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class MeasureTaskInitService extends AbstractJobHandler<JobContext> {
    @Resource
    private MeasurePlanDAO measurePlanDAO;
    @Resource
    private MeasurePlanTaskDAO measurePlanTaskDAO;
    @Resource
    private MeasureTaskService measureTaskService;

    @Override
    protected void prepareContext(JobContext context) {
        context.setJobType(JobType.PLAN_PROCESS_TASK_INIT);
        context.setRedisLockKey(RedisLockKey.PLAN_PROCESS_TASK_INIT);
        super.prepareBatchNo(context);
    }

    @Override
    protected boolean isExecute(JobContext context) {
        // 绩效宽表是否完成
        boolean isJobDone = this.isJobDone(context.getBatchNo(), JobType.BASE_INDICATORS_IMPORT_JOB.getCode());
        if (!isJobDone) {
            return false;
        }
        // 队列目标是否完成
        isJobDone = this.isJobDone(context.getBatchNo(), JobType.QUEUE_TARGET_IMPORT_JOB.getCode());
        if (!isJobDone) {
            return false;
        }
        // 指标中心是否完成
        isJobDone = this.isJobDone(context.getBatchNo(), JobType.PERFORM_DATA_IMPORT_JOB.getCode());
        if (!isJobDone) {
            return false;
        }
        return super.isExecuteCommon(context);
    }

    @Override
    protected void dealData(JobContext context) {
        List<MeasurePlan> measurePlanEveryDayList = this.getPlanEveryDayList();
        List<MeasurePlan> measurePlanEveryMonthList = this.getPlanEveryMonthList();
        String batchNo = context.getBatchNo();

        measurePlanEveryDayList.forEach(measurePlan -> {
            MeasurePlanTask measurePlanTask = new MeasurePlanTask();
            measurePlanTask.setTaskId(StringConvertUtil.getUUID());
            measurePlanTask.setBatchNo(batchNo);
            measurePlanTask.setPlanCode(measurePlan.getPlanCode());
            measurePlanTask.setPlanName(measurePlan.getPlanName());
            boolean res = buildMeasurePlanTask(measurePlan, batchNo, measurePlanTask);
            if(res){
                measurePlanTaskDAO.insertSelective(measurePlanTask);
            }
        });
        measurePlanEveryMonthList.forEach(measurePlan -> {
            MeasurePlanTask measurePlanTask = new MeasurePlanTask();
            measurePlanTask.setTaskId(StringConvertUtil.getUUID());
            measurePlanTask.setBatchNo(batchNo);
            measurePlanTask.setPlanCode(measurePlan.getPlanCode());
            measurePlanTask.setPlanName(measurePlan.getPlanName());
            boolean res = buildMeasurePlanTask(measurePlan, batchNo, measurePlanTask);
            if(res){
                measurePlanTaskDAO.insertSelective(measurePlanTask);
            }
        });
        context.setSuccessDataNum(measurePlanEveryDayList.size() + measurePlanEveryMonthList.size());
    }

    @Override
    protected void postExecute(JobContext context) {
        super.postExecuteCommon(context);
    }

    /**
     * 获取每天跑的方案
     *
     * @return List<MeasurePlan>
     */
    private List<MeasurePlan> getPlanEveryDayList() {
        MeasurePlanExample measurePlanExample = new MeasurePlanExample();
        measurePlanExample.createCriteria()
                .andStatusEqualTo(RecordStatusEnum.ENABLE.name())
                .andEffectDateLessThanOrEqualTo(DateUtils.currentDay())
                .andFrequencyEqualTo(PlanFrequency.DAY.getCode())
                .andIsDeletedEqualTo(CommonFlag.NO.getCodeIntValue());
        return measurePlanDAO.selectByExample(measurePlanExample);
    }

    /**
     * 获取每月跑的方案
     *
     * @return List<MeasurePlan>
     */
    private List<MeasurePlan> getPlanEveryMonthList() {
        LocalDate now = LocalDate.now();
        LocalDate lastDayOfMonth = NewDateUtil.getLastDayOfMonth(now);
        MeasurePlanExample measurePlanExample = new MeasurePlanExample();
        MeasurePlanExample.Criteria criteria = measurePlanExample.createCriteria();
        criteria.andStatusEqualTo(RecordStatusEnum.ENABLE.name())
                .andEffectDateLessThanOrEqualTo(DateUtils.currentDay())
                .andFrequencyEqualTo(PlanFrequency.MONTH.getCode())
                .andIsDeletedEqualTo(CommonFlag.NO.getCodeIntValue());
        if (lastDayOfMonth.getDayOfMonth() == now.getDayOfMonth()) {
            criteria.andDateNoGreaterThanOrEqualTo(now.getDayOfMonth());
        } else {
            criteria.andDateNoEqualTo(now.getDayOfMonth());
        }
        return measurePlanDAO.selectByExample(measurePlanExample);
    }

    private boolean buildMeasurePlanTask(MeasurePlan measurePlan, String batchNo, MeasurePlanTask measurePlanTask) {
        Date measureDate = BatchNoUtil.getDsDateByBatchNo(batchNo);
        HashMap<String, Date> resMap = measureTaskService.getMeasureDate(measurePlan, batchNo);
        if(resMap.get(Constants.TRUE) != null){
            measurePlanTask.setMeasureDate(resMap.get(Constants.TRUE));
            measurePlanTask.setStatus(MeasureTaskStatus.INIT.getCode());
        } else {
            Date date = resMap.get(Constants.FALSE);
            if(date == null){
                return false;
            }else {
                measurePlanTask.setMeasureDate(date);
                measurePlanTask.setFailReason(Constants.FAIL_REASON);
            }
            measurePlanTask.setStatus(MeasureTaskStatus.FAIL.getCode());
        }
        return true;
    }
}
