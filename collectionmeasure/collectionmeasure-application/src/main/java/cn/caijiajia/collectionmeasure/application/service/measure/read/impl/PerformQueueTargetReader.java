package cn.caijiajia.collectionmeasure.application.service.measure.read.impl;

import cn.caijiajia.collectionmeasure.application.service.measure.read.AbstractReader;
import cn.caijiajia.collectionmeasure.application.service.perform.IndicatorService;
import cn.caijiajia.collectionmeasure.application.utils.BigDecimalUtil;
import cn.caijiajia.collectionmeasure.application.utils.NpeUtil;
import cn.caijiajia.collectionmeasure.domain.enums.IndexSourceEnum;
import cn.caijiajia.collectionmeasure.domain.enums.PerformFieldKey;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexValue;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureTask;
import cn.caijiajia.collectionmeasure.domain.measure.input.MeasureReaderInput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureReaderOutput;
import cn.caijiajia.collectionmeasure.dto.resp.QueryUserInfoResp;
import cn.caijiajia.collectionmeasure.infrastructure.dao.PerformQueueTargetDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformQueueTarget;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 绩效队列目标
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class PerformQueueTargetReader extends AbstractReader {
    @Resource
    private IndicatorService indicatorService;
    @Resource
    private PerformQueueTargetDAO performQueueTargetDAO;

    @Override
    public boolean isSupport(MeasureReaderInput readerInput) {
        return IndexSourceEnum.JX_MB.getCode().equals(readerInput.getIndexSource());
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
     * 读取指标值
     *
     * @param readerInput readerInput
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
        Date attendanceDateLimit = readerInput.getAttendanceDateLimit();
        Map<String, QueryUserInfoResp> queryUserInfoRespMap = indicatorService.getAllEmployeeIndicatorList(readerInput.getAttendanceDateLimit(),
                employeeNumberList, Collections.singletonList(PerformFieldKey.QUEUE_NAME.getCode()));
        List<String> queueNameList = queryUserInfoRespMap.values().stream().map(QueryUserInfoResp::getQueueName).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(queueNameList)) {
            log.info("queueNameList is empty,taskId:{},readerInput:{}", NpeUtil.getTaskId(readerInput), readerInput);
            // 无值的员工，默认空值
            return super.assembleDefaultMeasureIndexValue(measureDate, indexCode, employeeNumberList);
        }
        if (queueNameList.size() > 1) {
            log.info("queueNameList size > 1,taskId:{},queueNameList:{}", NpeUtil.getTaskId(readerInput), queueNameList);
        }
        List<PerformQueueTarget> performQueueTargetList = performQueueTargetDAO.selectByAttendanceDateAndQueueNames(attendanceDateLimit, queueNameList);
        if (CollectionUtils.isEmpty(performQueueTargetList)) {
            log.info("performQueueTargetList is null,taskId:{},readerInput:{}", NpeUtil.getTaskId(readerInput), readerInput);
            // 无值的员工，默认空值
            return super.assembleDefaultMeasureIndexValue(measureDate, indexCode, employeeNumberList);
        }
        log.debug("taskId:{},performQueueTargetList:{}", NpeUtil.getTaskId(readerInput), performQueueTargetList);
        Map<String, List<BigDecimal>> queueNameAndTargetMap = performQueueTargetList.stream()
                .collect(Collectors.groupingBy(PerformQueueTarget::getQueueName,
                        Collectors.mapping(PerformQueueTarget::getTargetValue, Collectors.toList())
                ));
        return employeeNumberList.stream()
                .map(employeeNumber -> {
                    BigDecimal fieldValue = this.getFieldValue(employeeNumber, queryUserInfoRespMap, queueNameAndTargetMap);
                    MeasureIndexValue measureIndexSourceValue = new MeasureIndexValue();
                    measureIndexSourceValue.setAttendanceDate(measureDate);
                    measureIndexSourceValue.setEmployeeNumber(employeeNumber);
                    measureIndexSourceValue.setSuccess(Boolean.TRUE);
                    measureIndexSourceValue.setFieldKey(indexCode);
                    measureIndexSourceValue.setFieldValue(BigDecimalUtil.getString(fieldValue));
                    return measureIndexSourceValue;
                })
                .collect(Collectors.toList());
    }

    /**
     * 获取值
     *
     * @param employeeNumber        工号
     * @param queryUserInfoRespMap  queryUserInfoRespMap
     * @param queueNameAndTargetMap queueNameAndTargetMap
     * @return BigDecimal
     */
    private BigDecimal getFieldValue(String employeeNumber, Map<String, QueryUserInfoResp> queryUserInfoRespMap, Map<String, List<BigDecimal>> queueNameAndTargetMap) {
        QueryUserInfoResp queryUserInfoResp = queryUserInfoRespMap.get(employeeNumber);
        if (queryUserInfoResp == null) {
            return BigDecimal.ZERO;
        }
        List<BigDecimal> targetValueList = queueNameAndTargetMap.get(queryUserInfoResp.getQueueName());
        if (CollectionUtils.isEmpty(targetValueList)) {
            return BigDecimal.ZERO;
        }
        return targetValueList.get(0);
    }

}
