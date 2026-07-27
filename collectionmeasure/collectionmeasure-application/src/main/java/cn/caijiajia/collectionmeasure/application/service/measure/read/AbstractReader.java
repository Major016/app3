package cn.caijiajia.collectionmeasure.application.service.measure.read;

import cn.caijiajia.collectionmeasure.application.utils.INameConvertEnumUtils;
import cn.caijiajia.collectionmeasure.application.utils.NewDateUtil;
import cn.caijiajia.collectionmeasure.application.utils.NpeUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.MeasureIndexDateRange;
import cn.caijiajia.collectionmeasure.domain.enums.PerformFieldKey;
import cn.caijiajia.collectionmeasure.domain.enums.ResponseCode;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexValue;
import cn.caijiajia.collectionmeasure.domain.measure.input.MeasureReaderInput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureReaderOutput;
import cn.caijiajia.collectionmeasure.infrastructure.dao.PerformBaseIndicatorDAO;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 读取抽象
 *
 * @author shijianpeng
 */
@Slf4j
public abstract class AbstractReader {
    @Resource
    protected PerformBaseIndicatorDAO performBaseIndicatorDAO;

    /**
     * 是否支持
     *
     * @param readerInput input
     * @return boolean true 是 false 否
     */
    public abstract boolean isSupport(MeasureReaderInput readerInput);

    /**
     * 读取
     *
     * @param readerInput input
     * @return MeasureReaderOutput output
     */
    public abstract MeasureReaderOutput read(MeasureReaderInput readerInput);

    /**
     * 解析日期类型-限制数据
     *
     * @param readerInput input
     */
    protected void parseDateRangeLimit(MeasureReaderInput readerInput) {
        Date attendanceDateLimit = readerInput.getAttendanceDateLimit();
        String dateRangeLimit = readerInput.getDateRangeLimit();
        // 默认
        LocalDate dateRangeStart = NewDateUtil.date2LocalDate(attendanceDateLimit), dateRangeEnd = NewDateUtil.date2LocalDate(attendanceDateLimit);
        // 日期范围校验
        MeasureIndexDateRange measureIndexDateRange = INameConvertEnumUtils.convertToEnum(MeasureIndexDateRange.class, dateRangeLimit);
        if (measureIndexDateRange == null) {
            readerInput.setDateRangeStart(NewDateUtil.localDate2Date(dateRangeStart));
            readerInput.setDateRangeEnd(NewDateUtil.localDate2Date(dateRangeEnd));
            return;
        }
        switch (measureIndexDateRange) {
            case TODAY:
                // 当天
                break;
            case CURRENT_UP_HALF_MONTH:
                // 本月~上半月
                dateRangeStart = NewDateUtil.getFirstDayOfMonth(dateRangeStart);
                // 超过15号
                if (dateRangeEnd.getDayOfMonth() > Constants.FIFTEEN) {
                    dateRangeEnd = NewDateUtil.getTargetDayOfMonth(dateRangeEnd, Constants.FIFTEEN);
                }
                break;
            case CURRENT_DOWN_HALF_MONTH:
                // 本月~下半月
                dateRangeStart = NewDateUtil.getTargetDayOfMonth(dateRangeStart, Constants.SIXTEEN);
                break;
            case UNTILDAY:
                // 本月至当天
                dateRangeStart = NewDateUtil.getFirstDayOfMonth(dateRangeStart);
                break;
            case LASTMONTH:
                // 上个月
                dateRangeStart = NewDateUtil.getFirstDayOfLastMonth(dateRangeStart);
                dateRangeEnd = NewDateUtil.getLastDayOfLastMonth(dateRangeEnd);
                break;
            case LAST_UP_HALF_MONTH:
                // 上个月~上半月
                dateRangeStart = NewDateUtil.getFirstDayOfLastMonth(dateRangeStart);
                dateRangeEnd = NewDateUtil.getTargetDayOfMonth(NewDateUtil.getLastMonth(dateRangeEnd), Constants.FIFTEEN);
                break;
            case LAST_DOWN_HALF_MONTH:
                // 上个月~下半月
                dateRangeStart = NewDateUtil.getTargetDayOfMonth(NewDateUtil.getLastMonth(dateRangeStart), Constants.SIXTEEN);
                dateRangeEnd = NewDateUtil.getLastDayOfLastMonth(dateRangeEnd);
                break;
            default:
                throw new CjjClientException(ResponseCode.UN_SUPPORT_ERROR.getCode(), ResponseCode.UN_SUPPORT_ERROR.getMsg());
        }
        readerInput.setDateRangeStart(NewDateUtil.localDate2Date(dateRangeStart));
        readerInput.setDateRangeEnd(NewDateUtil.localDate2Date(dateRangeEnd));
    }

    /**
     * 获取满足条件的工号
     *
     * @param readerInput input
     * @return List<String>
     */
    protected List<String> getEmployeeNumber(MeasureReaderInput readerInput) {
        Date attendanceDateLimit = readerInput.getAttendanceDateLimit();
        Set<String> queueNamesLimit = readerInput.getQueueNamesLimit();
        Set<String> jobLabelsLimit = readerInput.getJobLabelsLimit();
        // 时间 + 队列 + 作业标签(可能无)
        List<String> employeeNoBaseList = performBaseIndicatorDAO.selectEmployeeNumberByLimitRange(attendanceDateLimit,
                queueNamesLimit,
                PerformFieldKey.JOB_LABEL.getCode(),
                jobLabelsLimit);
        if (CollectionUtils.isEmpty(employeeNoBaseList)) {
            return Collections.emptyList();
        }
        // 跟选择的用户取交集
        List<String> employeeNumbers = readerInput.getEmployeeNumbers();
        if (CollectionUtils.isNotEmpty(employeeNumbers)) {
            // 交集
            employeeNoBaseList.retainAll(employeeNumbers);
            if (CollectionUtils.isEmpty(employeeNoBaseList)) {
                return Collections.emptyList();
            }
        }
        // 时间 + 队列 + 职场(可能无)
        Set<String> jobMarketsLimit = readerInput.getJobMarketsLimit();
        if (!CollectionUtils.isEmpty(jobMarketsLimit)) {
            // 时间 + 队列 + 职场
            List<String> employeeNumberByJobMarketList = performBaseIndicatorDAO.selectEmployeeNumberByLimitRange(attendanceDateLimit,
                    queueNamesLimit,
                    PerformFieldKey.JOB_MARKET.getCode(),
                    jobMarketsLimit);
            if (CollectionUtils.isEmpty(employeeNumberByJobMarketList)) {
                return Collections.emptyList();
            }
            // 交集
            employeeNoBaseList.retainAll(employeeNumberByJobMarketList);
            if (CollectionUtils.isEmpty(employeeNoBaseList)) {
                return Collections.emptyList();
            }
        }
        // 时间 + 队列 + 绩效标识(可能无)
        Set<String> specialTagsLimit = readerInput.getSpecialTagsLimit();
        if (!CollectionUtils.isEmpty(specialTagsLimit)) {
            // 时间 + 队列 + 绩效标识(可能无)
            List<String> employeeNumberBySpecialTagList = performBaseIndicatorDAO.selectEmployeeNumberByLimitRange(attendanceDateLimit,
                    queueNamesLimit,
                    PerformFieldKey.SPECIAL_TAG.getCode(),
                    specialTagsLimit);
            if (CollectionUtils.isEmpty(employeeNumberBySpecialTagList)) {
                return Collections.emptyList();
            }
            // 交集
            employeeNoBaseList.retainAll(employeeNumberBySpecialTagList);
            if (CollectionUtils.isEmpty(employeeNoBaseList)) {
                return Collections.emptyList();
            }
        }
        log.info("taskId:{},readerInput:{},employeeNumberList:{}", NpeUtil.getTaskId(readerInput), readerInput, employeeNoBaseList);
        return employeeNoBaseList;
    }

    /**
     * 添加默认指标值
     *
     * @param measureDate        测算日期
     * @param indexCode          指标Code
     * @param employeeNumberList 员工工号
     * @return List<MeasureIndexValue>
     */
    protected List<MeasureIndexValue> assembleDefaultMeasureIndexValue(Date measureDate, String indexCode, List<String> employeeNumberList) {
        return employeeNumberList.stream()
                .map(employeeNumber -> {
                    MeasureIndexValue measureIndexValue = new MeasureIndexValue();
                    measureIndexValue.setAttendanceDate(measureDate);
                    measureIndexValue.setEmployeeNumber(employeeNumber);
                    measureIndexValue.setSuccess(Boolean.TRUE);
                    measureIndexValue.setFieldKey(indexCode);
                    measureIndexValue.setFieldValue(Constants.ZERO_STR);
                    return measureIndexValue;
                }).collect(Collectors.toList());
    }
}
