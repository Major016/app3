package cn.caijiajia.collectionmeasure.application.service.measure.process.impl;

import cn.caijiajia.collectionmeasure.application.manager.measure.MeasureCalculateManger;
import cn.caijiajia.collectionmeasure.application.service.compute.AviatorExecutor;
import cn.caijiajia.collectionmeasure.application.service.compute.ComputeContextInfo;
import cn.caijiajia.collectionmeasure.application.service.measure.process.AbstractProcessor;
import cn.caijiajia.collectionmeasure.application.utils.INameConvertEnumUtils;
import cn.caijiajia.collectionmeasure.application.utils.NpeUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.IndexProcessTypeEnum;
import cn.caijiajia.collectionmeasure.domain.enums.IndexTypeEnum;
import cn.caijiajia.collectionmeasure.domain.enums.MeasureExecError;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexTreeVo;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexValue;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureTask;
import cn.caijiajia.collectionmeasure.domain.measure.input.MeasureProcessorInput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureProcessorOutput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureReaderOutput;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 公式加工
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class FormulaProcessor extends AbstractProcessor {

    @Resource
    private MeasureCalculateManger measureCalculateManger;

    @Override
    public boolean isSupport(MeasureProcessorInput processorInput) {
        return IndexProcessTypeEnum.CUSTOM_GC.name().equals(processorInput.getCurrentMeasureIndex().getProcessType());
    }

    @Override
    public MeasureProcessorOutput doProcess(MeasureProcessorInput processorInput) {
        MeasureIndexTreeVo currentMeasureIndex = processorInput.getCurrentMeasureIndex();
        String indexCode = currentMeasureIndex.getIndexCode();
        List<MeasureIndexValue> measureIndexTargetValueList = this.processFormula(processorInput);
        MeasureProcessorOutput processorOutput = new MeasureProcessorOutput();
        processorOutput.setIndexCode(indexCode);
        processorOutput.setMeasureIndexTargetValueList(measureIndexTargetValueList);
        return processorOutput;
    }

    /**
     * 公式加工
     *
     * @param processorInput input
     * @return List<MeasureIndexValue>
     */
    private List<MeasureIndexValue> processFormula(MeasureProcessorInput processorInput) {
        List<MeasureReaderOutput> readerOutputList = processorInput.getReaderOutputList();
        if (CollectionUtils.isEmpty(readerOutputList)) {
            return Collections.emptyList();
        }
        MeasureTask measureTask = processorInput.getMeasureTask();
        Date measureDate = measureTask.getMeasureDate();
        MeasureIndexTreeVo currentMeasureIndex = processorInput.getCurrentMeasureIndex();
        String indexCode = currentMeasureIndex.getIndexCode();
        String expression = currentMeasureIndex.getExpression();
        String subIndexCodesStr = currentMeasureIndex.getSubIndexCodes();
        List<MeasureIndexTreeVo> subChildren = currentMeasureIndex.getSubChildren();
        // 指标Code、类型map
        Map<String, String> indexCodeAndIndexTypeMap = CollectionUtils.isEmpty(subChildren) ? new HashMap<>() :
                subChildren.stream().collect(Collectors.toMap(MeasureIndexTreeVo::getIndexCode, MeasureIndexTreeVo::getIndexType));
        String[] subIndexCodes = subIndexCodesStr.split(Constants.COMMA_EN);
        // 获取指标Code、员工号、字段值map
        Map<String, Map<String, String>> indexCodeEmployeeNumberFieldValueMap = measureCalculateManger.getIndexCodeEmployeeNumberFieldValueMap(readerOutputList);
        // 计算上下文
        ComputeContextInfo computeContextInfo = new ComputeContextInfo();
        // 计算表达式调整
        computeContextInfo.setExpression(expression.replace(Constants.SINGLE_QUOTATION_EN, Constants.A));
        computeContextInfo.setCached(true);
        // 多指标: 取员工交集
        List<String> employeeNumberList = measureCalculateManger.intersectionSucEmployeeNumber(null, readerOutputList);
        log.info("taskId:{},size:{}", NpeUtil.getTaskId(processorInput), employeeNumberList.size());
        return employeeNumberList.stream()
                .map(employeeNumber -> {
                    MeasureIndexValue measureIndexTargetValue = new MeasureIndexValue();
                    measureIndexTargetValue.setAttendanceDate(measureDate);
                    measureIndexTargetValue.setEmployeeNumber(employeeNumber);
                    measureIndexTargetValue.setSuccess(Boolean.FALSE);
                    measureIndexTargetValue.setFieldKey(indexCode);
                    Map<String, Object> paramsMap = new HashMap<>(subIndexCodes.length);
                    String fieldValue;
                    try {
                        // 获取指标值
                        for (String subIndexCode : subIndexCodes) {
                            // 指标类型
                            String indexType = indexCodeAndIndexTypeMap.get(subIndexCode);
                            // 获取指标值
                            String subIndexCodeValueStr = this.getSubIndexCodeValue(indexCodeEmployeeNumberFieldValueMap, employeeNumber, subIndexCode);
                            // 转换类型
                            Object subIndexCodeValue = this.transformType(subIndexCode, indexType, subIndexCodeValueStr);
                            paramsMap.put(Constants.A + subIndexCode + Constants.A, subIndexCodeValue);
                        }
                        computeContextInfo.setParamsMap(paramsMap);
                        // 计算
                        fieldValue = AviatorExecutor.executeString(computeContextInfo);
                    } catch (NumberFormatException e) {
                        log.warn("transform error,taskId:{},indexCode:{}", NpeUtil.getTaskId(processorInput), indexCode, e);
                        measureIndexTargetValue.setFieldValue(MeasureExecError.FORMAT_ERROR.getDesc());
                        return measureIndexTargetValue;
                    } catch (Exception e) {
                        log.warn("execute fail,taskId:{},computeContextInfo:{}", NpeUtil.getTaskId(processorInput), computeContextInfo, e);
                        measureIndexTargetValue.setFieldValue(MeasureExecError.PROCESS_ERROR.getDesc());
                        return measureIndexTargetValue;
                    }
                    measureIndexTargetValue.setSuccess(Boolean.TRUE);
                    measureIndexTargetValue.setFieldValue(fieldValue);
                    return measureIndexTargetValue;
                })
                .collect(Collectors.toList());
    }

    /**
     * 数据类型转化
     *
     * @param indexCode  指标Code
     * @param indexType  类型
     * @param indexValue 指标值
     * @return Object
     */
    private Object transformType(String indexCode, String indexType, String indexValue) {
        // 类型枚举转化
        IndexTypeEnum indexTypeEnum = INameConvertEnumUtils.convertToEnum(IndexTypeEnum.class, indexType);
        if (indexTypeEnum == null) {
            log.debug("transform type fail:indexType is null,indexCode:{},indexValue:{}", indexCode, indexValue);
            return indexValue;
        }
        switch (indexTypeEnum) {
            case NUMBER:
                if (StringUtils.isBlank(indexValue)) {
                    return BigDecimal.ZERO;
                }
                // 数字类型
                return new BigDecimal(indexValue);
            case TEXT:
            case DATE:
            default:
                // 字符串
                return indexValue;
        }
    }

    /**
     * 获取指标值
     *
     * @param indexCodeEmployeeNumberFieldValueMap 指标Code、员工工号、指标Value的Map
     * @param employeeNumber                       员工工号
     * @param subIndexCode                         指标Code
     * @return String
     */
    private String getSubIndexCodeValue(Map<String, Map<String, String>> indexCodeEmployeeNumberFieldValueMap, String employeeNumber, String subIndexCode) {
        Map<String, String> temp = indexCodeEmployeeNumberFieldValueMap.get(subIndexCode);
        if (temp == null) {
            return null;
        }
        return temp.get(employeeNumber);
    }

}
