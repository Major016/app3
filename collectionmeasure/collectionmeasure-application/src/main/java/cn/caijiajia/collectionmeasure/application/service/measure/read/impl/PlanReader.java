package cn.caijiajia.collectionmeasure.application.service.measure.read.impl;

import cn.caijiajia.collectionmeasure.application.service.measure.read.AbstractReader;
import cn.caijiajia.collectionmeasure.application.utils.DateUtils;
import cn.caijiajia.collectionmeasure.application.utils.NpeUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.MeasureSubjectType;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexValue;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureTask;
import cn.caijiajia.collectionmeasure.domain.measure.input.MeasureReaderInput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureReaderOutput;
import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasurePlanTaskDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasurePlanTaskResultDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanTask;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanTaskResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 方案结果读取
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class PlanReader extends AbstractReader {
    @Resource
    private MeasurePlanTaskDAO measurePlanTaskDAO;
    @Resource
    private MeasurePlanTaskResultDAO measurePlanTaskResultDAO;

    @Override
    public boolean isSupport(MeasureReaderInput readerInput) {
        MeasureTask measureTask = readerInput.getMeasureTask();
        // 支持方案虚拟指标
        return MeasureSubjectType.REPORT.equals(measureTask.getSubjectType());
    }

    @Override
    public MeasureReaderOutput read(MeasureReaderInput readerInput) {
        // 读取方案数据
        return this.getMeasureIndexSourceValueList(readerInput);
    }

    /**
     * 读取指标值
     *
     * @param readerInput readerInput
     * @return List<MeasureIndexValue>
     */
    private MeasureReaderOutput getMeasureIndexSourceValueList(MeasureReaderInput readerInput) {
        List<String> employeeNumberList = readerInput.getEmployeeNumbers();
        String planCode = readerInput.getIndexCode();
        MeasureReaderOutput readerOutput = new MeasureReaderOutput();
        readerOutput.setIndexCode(planCode);
        // 圈方案
        MeasureTask measureTask = readerInput.getMeasureTask();
        Date reportDate = measureTask.getReportDate();
        // 开始结束日期
        Date startDate = DateUtils.getMonthStart(reportDate);
        Date endDate = DateUtils.getMonthEnd(reportDate);
        MeasurePlanTask measurePlanTask = measurePlanTaskDAO.getSuccessTaskByMonth(planCode, startDate, endDate);
        if (measurePlanTask == null) {
            log.info("plan no task suc,taskId:{},planCode:{}", NpeUtil.getTaskId(readerInput), planCode);
            // 无值的员工，默认空值
            readerOutput.setMeasureIndexSucSourceValueList(super.assembleDefaultMeasureIndexValue(reportDate, planCode, employeeNumberList));
            return readerOutput;
        }
        log.info("read plan task result,taskId:{},planCode:{}", NpeUtil.getTaskId(readerInput), planCode);
        // 圈数据
        String taskId = measurePlanTask.getTaskId();
        List<MeasurePlanTaskResult> measurePlanTaskResultList = measurePlanTaskResultDAO.selectByTaskIdAndEmployeeNumber(taskId, employeeNumberList);
        if (CollectionUtils.isEmpty(measurePlanTaskResultList)) {
            log.info("plan no task result,taskId:{},planCode:{}", NpeUtil.getTaskId(readerInput), planCode);
            // 无值的员工，默认空值
            readerOutput.setMeasureIndexSucSourceValueList(super.assembleDefaultMeasureIndexValue(reportDate, planCode, employeeNumberList));
            return readerOutput;
        }
        Date measureDate = measurePlanTask.getMeasureDate();
        // 成功的数据
        List<MeasureIndexValue> measureIndexSucSourceValueList = new ArrayList<>();
        // 选择的全部工号
        List<String> chooseEmployeeNumberList = new ArrayList<>(employeeNumberList);
        // 遍历分组
        measurePlanTaskResultList
                .forEach(measurePlanTaskResult -> {
                    String employeeNumber = measurePlanTaskResult.getEmployeeNumber();
                    chooseEmployeeNumberList.remove(employeeNumber);
                    // 封装指标值
                    MeasureIndexValue measureIndexSourceValue = new MeasureIndexValue();
                    measureIndexSourceValue.setAttendanceDate(measureDate);
                    measureIndexSourceValue.setEmployeeNumber(employeeNumber);
                    String result = measurePlanTaskResult.getResult();
                    // 方案是否成功
                    boolean isSuc = StringUtils.isNotBlank(result);
                    measureIndexSourceValue.setSuccess(isSuc);
                    measureIndexSourceValue.setFieldKey(planCode);
                    measureIndexSourceValue.setFieldValue(isSuc ? result : measurePlanTaskResult.getResultMsg());
                    measureIndexSucSourceValueList.add(measureIndexSourceValue);
                });
        // 补充不在该方案里的员工
        chooseEmployeeNumberList.forEach(employeeNumber->{
            // 封装指标值
            MeasureIndexValue measureIndexSourceValue = new MeasureIndexValue();
            measureIndexSourceValue.setAttendanceDate(measureDate);
            measureIndexSourceValue.setEmployeeNumber(employeeNumber);
            measureIndexSourceValue.setSuccess(Boolean.TRUE);
            measureIndexSourceValue.setFieldKey(planCode);
            measureIndexSourceValue.setFieldValue(Constants.ZERO_STR);
            measureIndexSucSourceValueList.add(measureIndexSourceValue);
        });
        // 封装输出
        readerOutput.setMeasureIndexSucSourceValueList(measureIndexSucSourceValueList);
        return readerOutput;
    }

}