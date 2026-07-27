package cn.caijiajia.collectionmeasure.application.service.measure.read.impl;

import cn.caijiajia.collectionmeasure.application.service.measure.read.AbstractReader;
import cn.caijiajia.collectionmeasure.application.utils.BigDecimalUtil;
import cn.caijiajia.collectionmeasure.application.utils.NewDateUtil;
import cn.caijiajia.collectionmeasure.application.utils.NpeUtil;
import cn.caijiajia.collectionmeasure.domain.enums.CountType;
import cn.caijiajia.collectionmeasure.domain.enums.IndexSourceEnum;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexValue;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureTask;
import cn.caijiajia.collectionmeasure.domain.measure.input.MeasureReaderInput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureReaderOutput;
import cn.caijiajia.collectionmeasure.infrastructure.dao.PerformBehaviorInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformBehaviorInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 绩效奖惩
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class PerformBehaviorReader extends AbstractReader {
    @Resource
    private PerformBehaviorInfoDAO performBehaviorInfoDAO;

    @Override
    public boolean isSupport(MeasureReaderInput readerInput) {
        return IndexSourceEnum.JX_JCKF.getCode().equals(readerInput.getIndexSource());
    }

    @Override
    public MeasureReaderOutput read(MeasureReaderInput readerInput) {
        String indexCode = readerInput.getIndexCode();
        List<MeasureIndexValue> measureIndexSourceValueList = this.getMeasureIndexSourceValueList(readerInput);
        MeasureReaderOutput readerOutput = new MeasureReaderOutput();
        readerOutput.setIndexCode(indexCode);
        readerOutput.setMeasureIndexSucSourceValueList(measureIndexSourceValueList);
        return readerOutput;
    }

    /**
     * 获取奖惩指标值
     *
     * @param readerInput input
     * @return List<MeasureIndexValue>
     */
    private List<MeasureIndexValue> getMeasureIndexSourceValueList(MeasureReaderInput readerInput) {
        // 圈人
        String indexCode = readerInput.getIndexCode();
        List<String> employeeNumberList = super.getEmployeeNumber(readerInput);
        if (CollectionUtils.isEmpty(employeeNumberList)) {
            log.info("can't read employee number,taskId:{},indexCode:{},readerInput:{}", NpeUtil.getTaskId(readerInput), indexCode, readerInput);
            return Collections.emptyList();
        }
        // 圈数据：数据是本月到当天
        Date dateRangeEnd = readerInput.getAttendanceDateLimit();
        Date dateRangeStart = NewDateUtil.localDate2Date(NewDateUtil.getFirstDayOfMonth(NewDateUtil.date2LocalDate(dateRangeEnd)));
        List<PerformBehaviorInfo> performBehaviorInfoList = performBehaviorInfoDAO.selectSimpleByParam(dateRangeStart,
                dateRangeEnd,
                employeeNumberList);
        log.info("taskId:{},dateRangeStart:{},dateRangeEnd:{},performBehaviorInfoList:{}", NpeUtil.getTaskId(readerInput), dateRangeStart, dateRangeEnd, performBehaviorInfoList.size());
        Map<String, List<PerformBehaviorInfo>> performBehaviorInfoMap = performBehaviorInfoList.stream()
                .collect(Collectors.groupingBy(PerformBehaviorInfo::getEmployeeNo));
        MeasureTask measureTask = readerInput.getMeasureTask();
        Date measureDate = measureTask.getMeasureDate();
        return employeeNumberList
                .stream()
                .map(employeeNumber -> {
                    MeasureIndexValue measureIndexSourceValue = new MeasureIndexValue();
                    measureIndexSourceValue.setAttendanceDate(measureDate);
                    measureIndexSourceValue.setEmployeeNumber(employeeNumber);
                    measureIndexSourceValue.setSuccess(Boolean.TRUE);
                    measureIndexSourceValue.setFieldKey(indexCode);
                    measureIndexSourceValue.setFieldValue(BigDecimalUtil.getString(this.sum(performBehaviorInfoMap.get(employeeNumber))));
                    return measureIndexSourceValue;
                })
                .collect(Collectors.toList());
    }

    /**
     * 计算和
     *
     * @param performBehaviorInfoList performBehaviorInfoList
     * @return BigDecimal
     */
    private BigDecimal sum(List<PerformBehaviorInfo> performBehaviorInfoList) {
        if (CollectionUtils.isEmpty(performBehaviorInfoList)) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = new BigDecimal(0);
        for (PerformBehaviorInfo performBehaviorInfo : performBehaviorInfoList) {
            if (CountType.ADD.getCode().equals(performBehaviorInfo.getCountType())) {
                sum = sum.add(performBehaviorInfo.getAmount());
            }
            if (CountType.REDUCE.getCode().equals(performBehaviorInfo.getCountType())) {
                sum = sum.subtract(performBehaviorInfo.getAmount());
            }
        }
        return sum;
    }

}
