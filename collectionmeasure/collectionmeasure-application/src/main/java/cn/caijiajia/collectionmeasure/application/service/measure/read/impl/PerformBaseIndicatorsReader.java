package cn.caijiajia.collectionmeasure.application.service.measure.read.impl;

import cn.caijiajia.collectionmeasure.application.service.measure.read.AbstractReader;
import cn.caijiajia.collectionmeasure.application.utils.NpeUtil;
import cn.caijiajia.collectionmeasure.domain.enums.IndexSourceEnum;
import cn.caijiajia.collectionmeasure.domain.enums.MeasureExecError;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexValue;
import cn.caijiajia.collectionmeasure.domain.measure.input.MeasureReaderInput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureReaderOutput;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 绩效宽表-读取
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class PerformBaseIndicatorsReader extends AbstractReader {

    @Override
    public boolean isSupport(MeasureReaderInput readerInput) {
        // 支持绩效宽表
        return IndexSourceEnum.JX_KB.getCode().equals(readerInput.getIndexSource())
                // 支持指标中心
                || IndexSourceEnum.METRIC_SYS.getCode().equals(readerInput.getIndexSource());
    }

    @Override
    public MeasureReaderOutput read(MeasureReaderInput readerInput) {
        String indexCode = readerInput.getIndexCode();
        List<MeasureIndexValue> measureIndexSourceValueList = this.getMeasureIndexSourceValueList(readerInput);
        MeasureReaderOutput readerOutput = new MeasureReaderOutput();
        readerOutput.setIndexCode(indexCode);
        // 目标范围没有数据
        if (CollectionUtils.isEmpty(measureIndexSourceValueList)) {
            readerOutput.setMeasureIndexSucSourceValueList(measureIndexSourceValueList);
            return readerOutput;
        }
        // 区分异常数据
        Map<Long, Map<String, Long>> attendanceDateAndEmployeeNumberMap = measureIndexSourceValueList.stream()
                // 按照出勤日期汇总
                .collect(Collectors.groupingBy(measureIndexValue -> measureIndexValue.getAttendanceDate().getTime(),
                        // 按照员工工号，统计
                        Collectors.groupingBy(MeasureIndexValue::getEmployeeNumber, Collectors.counting())));
        // 得出异常数据
        Set<String> errorEmployeeNumberSet = attendanceDateAndEmployeeNumberMap.values().stream()
                .map(employeeNumberMap -> employeeNumberMap.entrySet().stream()
                        // 拿到map遍历，并识别出异常数据
                        .filter(entry -> this.isEmployeeNumberError(entry.getValue()))
                        // 合并数据
                        .map(Map.Entry::getKey)
                        // 合并数据
                        .collect(Collectors.toCollection(HashSet::new)))
                .flatMap(Collection::stream)
                .collect(Collectors.toCollection(HashSet::new));
        // 无异常数据
        if (CollectionUtils.isEmpty(errorEmployeeNumberSet)) {
            readerOutput.setMeasureIndexSucSourceValueList(measureIndexSourceValueList);
            return readerOutput;
        }
        log.debug("taskId:{},errorEmployeeNumberSet:{}", NpeUtil.getTaskId(readerInput), errorEmployeeNumberSet);
        // 过滤异常数据
        List<MeasureIndexValue> measureIndexSucSourceValueList = new ArrayList<>();
        List<MeasureIndexValue> measureIndexErrorSourceValueList = new ArrayList<>();
        Set<String> hasAddEmpoyeeNumberSet = new HashSet<>();
        for (MeasureIndexValue measureIndexValue : measureIndexSourceValueList) {
            String employeeNumber = measureIndexValue.getEmployeeNumber();
            if (errorEmployeeNumberSet.contains(employeeNumber)) {
                // 如果是异常工号 且未加入过，则加入异常List
                if (!hasAddEmpoyeeNumberSet.contains(employeeNumber)) {
                    measureIndexValue.setSuccess(false);
                    measureIndexValue.setFieldValue(MeasureExecError.MULTIPLE_QUEUE_NAME_ERROR.getDesc());
                    measureIndexErrorSourceValueList.add(measureIndexValue);
                    hasAddEmpoyeeNumberSet.add(employeeNumber);
                }
                // 异常数据加入过，则丢弃，以确保指标计算明细数据，仅存在1条
                continue;
            }
            measureIndexSucSourceValueList.add(measureIndexValue);
        }
        readerOutput.setMeasureIndexSucSourceValueList(measureIndexSucSourceValueList);
        readerOutput.setMeasureIndexErrorSourceValueList(measureIndexErrorSourceValueList);
        return readerOutput;
    }

    /**
     * 获取满足条件的工号
     *
     * @param readerInput input
     * @return List<MeasureIndexValue>
     */
    protected List<MeasureIndexValue> getMeasureIndexSourceValueList(MeasureReaderInput readerInput) {
        // 圈人
        String indexCode = readerInput.getIndexCode();
        List<String> employeeNumberList = super.getEmployeeNumber(readerInput);
        if (CollectionUtils.isEmpty(employeeNumberList)) {
            log.info("can't read employee number,taskId:{},indexCode:{},readerInput:{}", NpeUtil.getTaskId(readerInput), indexCode, readerInput);
            return Collections.emptyList();
        }
        // 圈数据
        super.parseDateRangeLimit(readerInput);
        Date dateRangeStart = readerInput.getDateRangeStart();
        Date dateRangeEnd = readerInput.getDateRangeEnd();
        Set<String> queueNamesLimit = readerInput.getQueueNamesLimit();
        return super.performBaseIndicatorDAO.selectSimpleByLimitRange(dateRangeStart,
                dateRangeEnd,
                employeeNumberList,
                queueNamesLimit,
                indexCode);
    }

    /**
     * 是否员工数据异常
     *
     * @param count 统计
     * @return boolean
     */
    private boolean isEmployeeNumberError(long count) {
        return count > 1;
    }

}
