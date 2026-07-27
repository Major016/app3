package cn.caijiajia.collectionmeasure.application.service.measure.process.impl;

import cn.caijiajia.collectionmeasure.application.service.measure.process.AbstractProcessor;
import cn.caijiajia.collectionmeasure.application.service.perform.IndicatorService;
import cn.caijiajia.collectionmeasure.application.utils.BigDecimalUtil;
import cn.caijiajia.collectionmeasure.application.utils.NpeUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.IndexProcessTypeEnum;
import cn.caijiajia.collectionmeasure.domain.enums.MeasureExecError;
import cn.caijiajia.collectionmeasure.domain.enums.MeasureIndexFunction;
import cn.caijiajia.collectionmeasure.domain.enums.ResponseCode;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexTreeVo;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexValue;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureTask;
import cn.caijiajia.collectionmeasure.domain.measure.input.MeasureProcessorInput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureProcessorOutput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureReaderOutput;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 统计加工
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class StatisticsProcessor extends AbstractProcessor {
    @Resource
    private IndicatorService indicatorService;

    @Override
    public boolean isSupport(MeasureProcessorInput processorInput) {
        return IndexProcessTypeEnum.CUSTOM_TJ.name().equals(processorInput.getCurrentMeasureIndex().getProcessType());
    }

    @Override
    public MeasureProcessorOutput doProcess(MeasureProcessorInput processorInput) {
        if (super.isSingleMeasureIndexInputError(processorInput)) {
            // 空数据
            return super.emptyProcessorOutput(processorInput);
        }
        List<MeasureReaderOutput> readerOutputList = processorInput.getReaderOutputList();
        if (CollectionUtils.isEmpty(readerOutputList)) {
            // 空数据
            return super.emptyProcessorOutput(processorInput);
        }
        MeasureIndexTreeVo currentMeasureIndex = processorInput.getCurrentMeasureIndex();
        String indexCode = currentMeasureIndex.getIndexCode();
        // 统计指标仅支持嵌套一个指标
        if (readerOutputList.size() > 1) {
            log.error("statistics not support multiple measureIndex,taskId:{},indexCode:{}", NpeUtil.getTaskId(processorInput), indexCode);
            throw new CjjClientException(ResponseCode.UN_SUPPORT_ERROR.getCode(), ResponseCode.UN_SUPPORT_ERROR.getMsg());
        }
        MeasureReaderOutput readerOutput = readerOutputList.get(0);
        // 获取测算日期
        MeasureTask measureTask = processorInput.getMeasureTask();
        Date measureDate = measureTask.getMeasureDate();
        Set<String> grouping = processorInput.getGrouping();
        List<MeasureIndexValue> measureIndexSucSourceValueList = readerOutput.getMeasureIndexSucSourceValueList();
        // 分组
        Collection<List<MeasureIndexValue>> measureIndexSucSourceValueGroupList = this.grouping(measureDate,
                grouping, measureIndexSucSourceValueList);
        if (CollectionUtils.isEmpty(measureIndexSucSourceValueGroupList)) {
            log.warn("grouping result empty,taskId:{},indexCode:{}", NpeUtil.getTaskId(processorInput), indexCode);
            return super.emptyProcessorOutput(processorInput);
        }
        String function = currentMeasureIndex.getFunction();
        // 统计
        List<MeasureIndexValue> measureIndexTargetValueAllList = measureIndexSucSourceValueGroupList.stream()
                .map(groupList -> {
                    BigDecimal fieldValue;
                    try {
                        // 统计
                        fieldValue = this.statistics(indexCode, function, groupList);
                    } catch (NumberFormatException e) {
                        // 格式化异常处理
                        return super.errorIndexValue(measureDate, indexCode, groupList, MeasureExecError.FORMAT_ERROR.getDesc());
                    }
                    if (fieldValue == null) {
                        // 数据计算为空
                        return super.errorIndexValue(measureDate, indexCode, groupList, MeasureExecError.FORMAT_ERROR.getDesc());
                    }
                    // 组装结果
                    return this.assembleMeasureIndexTargetValue(measureDate, indexCode, fieldValue, groupList);
                })
                .flatMap(List::stream)
                .collect(Collectors.toList());
        // 结果
        MeasureProcessorOutput processorOutput = new MeasureProcessorOutput();
        processorOutput.setIndexCode(indexCode);
        processorOutput.setMeasureIndexTargetValueList(measureIndexTargetValueAllList);
        return processorOutput;
    }

    /**
     * 分组
     *
     * @param measureIndexSucSourceValueList 源指标-加工成功
     * @return Collection<List < MeasureIndexValue>>
     */
    private Collection<List<MeasureIndexValue>> grouping(Date measureDate, Set<String> groupingStrSet, List<MeasureIndexValue> measureIndexSucSourceValueList) {
        if (CollectionUtils.isEmpty(groupingStrSet)) {
            // 无需分组
            return Collections.singleton(measureIndexSucSourceValueList);
        }
        // 员工工号
        List<String> employeeNoList = measureIndexSucSourceValueList.stream().map(MeasureIndexValue::getEmployeeNumber).collect(Collectors.toList());
        // 获取员工信息
        Map<String, Map<String, String>> queryUserInfoRespMap = indicatorService.getAllEmployeeIndicatorMapList(measureDate, employeeNoList, new ArrayList<>(groupingStrSet));
        // 分组数据
        Map<String, List<MeasureIndexValue>> groupingMap = new HashMap<>();
        for (MeasureIndexValue measureIndexValue : measureIndexSucSourceValueList) {
            // key
            StringBuilder sb = new StringBuilder();
            for (String groupingStr : groupingStrSet) {
                String employeeNumber = measureIndexValue.getEmployeeNumber();
                // 获取当前员工信息
                Map<String, String> fieldKeyAndValueMap = queryUserInfoRespMap.get(employeeNumber);
                if (fieldKeyAndValueMap == null) {
                    log.error("fieldKeyAndValueMap is null,measureDate:{},employeeNumber:{}", measureDate, employeeNumber);
                    throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(),
                            "员工:" + employeeNumber + Constants.COMMA_EN +
                                    "指标Code:" + groupingStr + Constants.COMMA_EN +
                                    MeasureExecError.GROUPING_DATA_MISS_ERROR.getDesc());
                }
                String fieldValue = fieldKeyAndValueMap.get(groupingStr);
                if (StringUtils.isBlank(fieldValue)) {
                    log.error("fieldValue is null,measureDate:{},employeeNumber:{}", measureDate, employeeNumber);
                    throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(),
                            "员工" + employeeNumber + Constants.COMMA_EN +
                                    "指标Code:" + groupingStr + Constants.COMMA_EN +
                                    MeasureExecError.GROUPING_DATA_MISS_ERROR.getDesc());
                }
                sb.append(fieldValue);
            }
            String key = sb.toString();
            // 分组
            List<MeasureIndexValue> measureIndexValueList = groupingMap.getOrDefault(key, new ArrayList<>());
            measureIndexValueList.add(measureIndexValue);
            groupingMap.put(key, measureIndexValueList);
        }
        return groupingMap.values();
    }

    /**
     * 统计
     *
     * @param indexCode                      指标Code
     * @param function                       统计函数
     * @param measureIndexSucSourceValueList 源指标-加工成功
     * @return BigDecimal
     */
    public BigDecimal statistics(String indexCode, String function, List<MeasureIndexValue> measureIndexSucSourceValueList) {
        MeasureIndexFunction measureIndexFunction = MeasureIndexFunction.getByCode(function);
        switch (measureIndexFunction) {
            case AVG:
                return this.avg(indexCode, measureIndexSucSourceValueList);
            case SUM:
                return this.sum(indexCode, measureIndexSucSourceValueList);
            case MAX:
                return this.max(measureIndexSucSourceValueList);
            case MIN:
                return this.min(measureIndexSucSourceValueList);
            case MEDIAN:
                return this.median(measureIndexSucSourceValueList);
            default:
                return null;
        }
    }

    /**
     * 中位数
     *
     * @param measureIndexSucSourceValueList 源指标-加工成功
     * @return BigDecimal
     */
    private BigDecimal median(List<MeasureIndexValue> measureIndexSucSourceValueList) {
        List<BigDecimal> measureValueList = measureIndexSucSourceValueList.stream().map(measureIndexValue -> new BigDecimal(measureIndexValue.getFieldValue())).collect(Collectors.toList());
        BigDecimal fieldValue;
        //排序
        Collections.sort(measureValueList);
        int size = measureValueList.size();
        if (size % 2 == 1) {
            fieldValue = measureValueList.get((size - 1) / 2);
        } else {
            fieldValue = (measureValueList.get(size / 2 - 1).add(measureValueList.get(size / 2))).divide(new BigDecimal(2), 6, RoundingMode.HALF_UP);
        }
        return fieldValue;
    }

    /**
     * 最小值
     *
     * @param measureIndexSucSourceValueList 源指标-加工成功
     * @return BigDecimal
     */
    private BigDecimal min(List<MeasureIndexValue> measureIndexSucSourceValueList) {
        return measureIndexSucSourceValueList.stream().map(measureIndexValue -> new BigDecimal(measureIndexValue.getFieldValue())).min(BigDecimal::compareTo).get();
    }

    /**
     * 最大值
     *
     * @param measureIndexSucSourceValueList 源指标-加工成功
     * @return BigDecimal
     */
    private BigDecimal max(List<MeasureIndexValue> measureIndexSucSourceValueList) {
        return measureIndexSucSourceValueList.stream().map(measureIndexValue -> new BigDecimal(measureIndexValue.getFieldValue())).max(BigDecimal::compareTo).get();
    }

    /**
     * 平均
     *
     * @param indexCode                      指标Code
     * @param measureIndexSucSourceValueList 源指标-加工成功
     * @return BigDecimal
     */
    private BigDecimal avg(String indexCode, List<MeasureIndexValue> measureIndexSucSourceValueList) {
        BigDecimal fieldValue = this.sum(indexCode, measureIndexSucSourceValueList);
        return fieldValue.divide(new BigDecimal(measureIndexSucSourceValueList.size()), 6, RoundingMode.HALF_UP);
    }

    /**
     * 求和
     *
     * @param indexCode                      指标Code
     * @param measureIndexSucSourceValueList 源指标-加工成功
     * @return BigDecimal
     */
    private BigDecimal sum(String indexCode, List<MeasureIndexValue> measureIndexSucSourceValueList) {
        BigDecimal fieldValue = new BigDecimal(0);
        for (MeasureIndexValue measureIndexSourceValue : measureIndexSucSourceValueList) {
            try {
                fieldValue = fieldValue.add(new BigDecimal(measureIndexSourceValue.getFieldValue()));
            } catch (NumberFormatException e) {
                log.warn("is not a number,indexCode:{},fieldValue:{}", indexCode, measureIndexSourceValue.getFieldValue());
                throw e;
            }
        }
        return fieldValue;
    }

    /**
     * 组装指标计算结果
     *
     * @param measureDate                    测算日期
     * @param indexCode                      指标Code
     * @param fieldValue                     指标Value
     * @param measureIndexSucSourceValueList 源指标-加工成功
     * @return List<MeasureIndexValue>
     */
    private List<MeasureIndexValue> assembleMeasureIndexTargetValue(Date measureDate, String indexCode, BigDecimal fieldValue, List<MeasureIndexValue> measureIndexSucSourceValueList) {
        String fieldValueStr = BigDecimalUtil.getString(fieldValue);
        return measureIndexSucSourceValueList.stream()
                .map(MeasureIndexValue::getEmployeeNumber)
                .distinct()
                .map(employeeNumber -> {
                    MeasureIndexValue measureIndexTargetValue = new MeasureIndexValue();
                    measureIndexTargetValue.setAttendanceDate(measureDate);
                    measureIndexTargetValue.setEmployeeNumber(employeeNumber);
                    measureIndexTargetValue.setSuccess(Boolean.TRUE);
                    measureIndexTargetValue.setFieldKey(indexCode);
                    measureIndexTargetValue.setFieldValue(fieldValueStr);
                    return measureIndexTargetValue;
                }).collect(Collectors.toList());
    }
}
