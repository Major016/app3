package cn.caijiajia.collectionmeasure.application.service.measure.read.impl;

import cn.caijiajia.collectionmeasure.application.service.measure.read.AbstractReader;
import cn.caijiajia.collectionmeasure.application.service.perform.IndicatorService;
import cn.caijiajia.collectionmeasure.application.utils.BigDecimalUtil;
import cn.caijiajia.collectionmeasure.application.utils.NpeUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.IndexSourceEnum;
import cn.caijiajia.collectionmeasure.domain.enums.PerformFieldKey;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexValue;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureTask;
import cn.caijiajia.collectionmeasure.domain.measure.input.MeasureReaderInput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureReaderOutput;
import cn.caijiajia.collectionmeasure.dto.resp.QueryUserInfoResp;
import cn.caijiajia.collectionmeasure.infrastructure.dao.PerformCityBaseDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformCityBase;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformCityBaseExample;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 绩效Base
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class PerformCityBaseReader extends AbstractReader {
    @Resource
    private PerformCityBaseDAO performCityBaseDAO;
    @Resource
    private IndicatorService indicatorService;

    @Override
    public boolean isSupport(MeasureReaderInput readerInput) {
        return IndexSourceEnum.JX_BASE.getCode().equals(readerInput.getIndexSource());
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
        // 圈数据
        MeasureTask measureTask = readerInput.getMeasureTask();
        Date measureDate = measureTask.getMeasureDate();
        Map<String, QueryUserInfoResp> queryUserInfoRespMap = indicatorService.getAllEmployeeIndicatorList(readerInput.getAttendanceDateLimit(),
                employeeNumberList, Arrays.asList(PerformFieldKey.QUEUE_NAME.getCode(), PerformFieldKey.JOB_MARKET.getCode()));
        log.debug("taskId:{},queryUserInfoRespMap:{}", NpeUtil.getTaskId(readerInput), queryUserInfoRespMap);
        List<String> allJobMarketList = queryUserInfoRespMap.values().stream().map(QueryUserInfoResp::getJobMarket).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(allJobMarketList)) {
            log.info("jobMarketList is empty,taskId:{},readerInput:{}", NpeUtil.getTaskId(readerInput), readerInput);
            // 无值的员工，默认空值
            return super.assembleDefaultMeasureIndexValue(measureDate, indexCode, employeeNumberList);
        }
        List<String> queueNameList = queryUserInfoRespMap.values().stream().map(QueryUserInfoResp::getQueueName).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(queueNameList)) {
            log.info("queueNameList is empty,taskId:{},readerInput:{}", NpeUtil.getTaskId(readerInput), readerInput);
            // 无值的员工，默认空值
            return super.assembleDefaultMeasureIndexValue(measureDate, indexCode, employeeNumberList);
        }
        if (queueNameList.size() > 1) {
            log.info("queueNameList size > 1,taskId:{},queueNameList:{}", NpeUtil.getTaskId(readerInput), queueNameList);
        }
        PerformCityBaseExample performCityBaseExample = new PerformCityBaseExample();
        performCityBaseExample.createCriteria()
                .andQueueNameIn(queueNameList)
                .andCityIn(allJobMarketList);
        List<PerformCityBase> performCityBaseList = performCityBaseDAO.selectByExample(performCityBaseExample);
        log.debug("taskId:{},performCityBaseList:{}", NpeUtil.getTaskId(readerInput), performCityBaseList);
        // queueName, city, base
        Map<String, Map<String, BigDecimal>> queueNameCityBaseMap =
                performCityBaseList.stream()
                        .collect(Collectors.groupingBy(PerformCityBase::getQueueName,
                                Collectors.toMap(PerformCityBase::getCity, PerformCityBase::getBase, (k1, k2) -> k2)));
        return employeeNumberList.stream()
                .map(employeeNumber -> {
                    MeasureIndexValue measureIndexSourceValue = new MeasureIndexValue();
                    measureIndexSourceValue.setAttendanceDate(measureDate);
                    measureIndexSourceValue.setEmployeeNumber(employeeNumber);
                    measureIndexSourceValue.setSuccess(Boolean.TRUE);
                    measureIndexSourceValue.setFieldKey(indexCode);
                    QueryUserInfoResp queryUserInfoResp = queryUserInfoRespMap.get(employeeNumber);
                    if (queryUserInfoResp == null) {
                        log.info("queryUserInfoResp is null,taskId:{},measureDate:{},employeeNumber:{}", NpeUtil.getTaskId(readerInput), measureDate, employeeNumber);
                        // 无值的员工，默认空值
                        measureIndexSourceValue.setFieldValue(Constants.ZERO_STR);
                        return measureIndexSourceValue;
                    }
                    Map<String, BigDecimal> cityBaseMap = queueNameCityBaseMap.get(queryUserInfoResp.getQueueName());
                    if (cityBaseMap == null) {
                        log.info("cityBaseMap is null,taskId:{},measureDate:{},employeeNumber:{}", NpeUtil.getTaskId(readerInput), measureDate, employeeNumber);
                        // 无值的员工，默认空值
                        measureIndexSourceValue.setFieldValue(Constants.ZERO_STR);
                        return measureIndexSourceValue;
                    }
                    BigDecimal fieldValue = cityBaseMap.get(queryUserInfoResp.getJobMarket());
                    if (fieldValue == null) {
                        log.info("fieldValue is null,taskId:{},measureDate:{},employeeNumber:{}", NpeUtil.getTaskId(readerInput), measureDate, employeeNumber);
                        // 无值的员工，默认空值
                        measureIndexSourceValue.setFieldValue(Constants.ZERO_STR);
                        return measureIndexSourceValue;
                    }
                    measureIndexSourceValue.setFieldValue(BigDecimalUtil.getString(fieldValue));
                    return measureIndexSourceValue;
                })
                .collect(Collectors.toList());
    }

}
