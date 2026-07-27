package cn.caijiajia.collectionmeasure.application.service.measure;

import cn.caijiajia.collectionmeasure.application.converter.MeasurePlanHistoryTaskConverter;
import cn.caijiajia.collectionmeasure.application.converter.MeasurePlanHistoryTaskDetailConverter;
import cn.caijiajia.collectionmeasure.application.converter.MeasurePlanHistoryTaskResultConverter;
import cn.caijiajia.collectionmeasure.application.utils.StringConvertUtil;
import cn.caijiajia.collectionmeasure.domain.enums.*;
import cn.caijiajia.collectionmeasure.dto.req.TaskDeleteReq;
import cn.caijiajia.collectionmeasure.infrastructure.dao.*;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.*;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * measure transactional service/measure包下的事务服务
 * @author qiumingli
 */
@Service
public class MeasureTransactionalService {

    @Resource
    private MeasurePlanDAO measurePlanDAO;
    @Resource
    private MeasurePlanTaskDAO measurePlanTaskDAO;
    @Resource
    private MeasurePlanHistoryTaskConverter measurePlanHistoryTaskConverter;
    @Resource
    private MeasurePlanHistoryTaskDAO measurePlanHistoryTaskDAO;
    @Resource
    private MeasurePlanTaskResultDAO measurePlanTaskResultDAO;
    @Resource
    private MeasurePlanHistoryTaskResultConverter measurePlanHistoryTaskResultConverter;
    @Resource
    private MeasurePlanHistoryTaskResultDAO measurePlanHistoryTaskResultDAO;
    @Resource
    private MeasurePlanTaskResultDetailDAO measurePlanTaskResultDetailDAO;
    @Resource
    private MeasurePlanHistoryTaskDetailDAO measurePlanHistoryTaskDetailDAO;
    @Resource
    private MeasurePlanHistoryTaskDetailConverter measurePlanHistoryTaskDetailConverter;

    /**
     * 删除旧task然后再新增一个
     * @param req TaskDeleteReq
     * @return MeasurePlanTask
     */
    @Transactional(rollbackFor = Exception.class)
    public MeasurePlanTask deleteOldTaskAndInsertTask(TaskDeleteReq req) {
        //删除正常 然后添加一条新数据
        MeasurePlanTask task = measurePlanTaskDAO.selectByTaskId(req.getTaskId());
        if (task == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "任务不存在，请检查！");
        }
        if (!MeasureTaskStatus.SUCCESS.getCode().equals(task.getStatus())
                && !MeasureTaskStatus.FAIL.getCode().equals(task.getStatus())) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "仅允许删除成功、失败状态的任务！");
        }
        // move task
        MeasurePlanHistoryTask historyTask = measurePlanHistoryTaskConverter.toMeasurePlanHistoryTask(task);
        historyTask.setTaskType(MeasureTaskType.REAL.getCode());
        measurePlanHistoryTaskDAO.insertSelective(historyTask);
        // delete task
        measurePlanTaskDAO.deleteByPrimaryKey(task.getId());
        List<MeasurePlanTaskResult> taskResultList = measurePlanTaskResultDAO.selectByTaskId(task.getTaskId());
        if (CollectionUtils.isNotEmpty(taskResultList)) {
            // move result
            List<MeasurePlanHistoryTaskResult> historyTaskResultList = measurePlanHistoryTaskResultConverter.toMeasurePlanHistoryTaskResult(taskResultList);
            measurePlanHistoryTaskResultDAO.batchInsertSelective(historyTaskResultList);
            // delete result
            MeasurePlanTaskResultExample taskResultExample = new MeasurePlanTaskResultExample();
            taskResultExample.createCriteria().andIdIn(taskResultList.stream().map(MeasurePlanTaskResult::getId).collect(Collectors.toList()));
            measurePlanTaskResultDAO.deleteByExample(taskResultExample);
        }
        List<MeasurePlanTaskResultDetail> taskDetailList = measurePlanTaskResultDetailDAO.selectByTaskId(task.getTaskId());
        if (CollectionUtils.isNotEmpty(taskDetailList)) {
            // move detail
            List<MeasurePlanHistoryTaskDetail> historyTaskDetailList = measurePlanHistoryTaskDetailConverter.toMeasurePlanHistoryTaskDetail(taskDetailList);
            measurePlanHistoryTaskDetailDAO.batchInsertSelective(historyTaskDetailList);
            // delete detail
            MeasurePlanTaskResultDetailExample taskDetailExample = new MeasurePlanTaskResultDetailExample();
            taskDetailExample.createCriteria().andIdIn(taskDetailList.stream().map(MeasurePlanTaskResultDetail::getId).collect(Collectors.toList()));
            measurePlanTaskResultDetailDAO.deleteByExample(taskDetailExample);
        }

        //判断plan是否存在
        MeasurePlan measurePlan = measurePlanDAO.selectByPlanCode(task.getPlanCode(), CommonFlag.NO.getCodeIntValue());
        if (measurePlan == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "方案不存在，请检查！");
        }
        if(RecordStatusEnum.DISABLE.name().equals(measurePlan.getStatus())){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "方案为停用状态，请检查！");
        }
        //判断下当前时间和实际计算日是否冲突,冲突抛异常
        Date now = new Date();
        task.setStatus(MeasureTaskStatus.INIT.getCode());
        task.setTaskId(StringConvertUtil.getUUID());
        task.setCreatedAt(now);
        task.setUpdatedAt(now);
        task.setTaskId(StringConvertUtil.getUUID());
        task.setFailReason("");
        task.setId(null);
        measurePlanTaskDAO.insertSelective(task);
        return task;
    }
}
