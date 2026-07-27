package cn.caijiajia.collectionmeasure.application.service.measure.process.impl;

import cn.caijiajia.collectionmeasure.application.service.measure.process.AbstractProcessor;
import cn.caijiajia.collectionmeasure.application.utils.BigDecimalUtil;
import cn.caijiajia.collectionmeasure.application.utils.NpeUtil;
import cn.caijiajia.collectionmeasure.domain.enums.IndexProcessTypeEnum;
import cn.caijiajia.collectionmeasure.domain.enums.MeasureExecError;
import cn.caijiajia.collectionmeasure.domain.enums.PerformComparisonInputType;
import cn.caijiajia.collectionmeasure.domain.enums.PerformComparisonIsAll;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexTreeVo;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexValue;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureTask;
import cn.caijiajia.collectionmeasure.domain.measure.input.MeasureProcessorInput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureProcessorOutput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureReaderOutput;
import cn.caijiajia.collectionmeasure.domain.perform.PerformComparisonRatio;
import cn.caijiajia.collectionmeasure.domain.perform.PerformComparisonRatioDetail;
import cn.caijiajia.collectionmeasure.infrastructure.dao.PerformComparisonRatioDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.PerformRatioDetailDAO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 对照加工
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class ComparisonProcessor extends AbstractProcessor {
    @Resource
    private PerformComparisonRatioDAO performComparisonRatioDAO;
    @Resource
    private PerformRatioDetailDAO performRatioDetailDAO;

    @Override
    public boolean isSupport(MeasureProcessorInput processorInput) {
        return IndexProcessTypeEnum.CUSTOM_DZ.name().equals(processorInput.getCurrentMeasureIndex().getProcessType());
    }

    @Override
    public MeasureProcessorOutput doProcess(MeasureProcessorInput processorInput) {
        if (super.isSingleMeasureIndexInputError(processorInput)) {
            return super.emptyProcessorOutput(processorInput);
        }
        MeasureTask measureTask = processorInput.getMeasureTask();
        Date measureDate = measureTask.getMeasureDate();
        MeasureIndexTreeVo currentMeasureIndex = processorInput.getCurrentMeasureIndex();
        List<MeasureReaderOutput> readerOutputList = processorInput.getReaderOutputList();
        String indexCode = currentMeasureIndex.getIndexCode();
        // 对照指标仅支持嵌套一个指标
        MeasureReaderOutput readerOutput = readerOutputList.get(0);
        List<MeasureIndexValue> measureIndexSucSourceValueList = readerOutput.getMeasureIndexSucSourceValueList();
        // 所有人的指标Value（已排序、已去重）
        List<BigDecimal> allSortedDistinctIndexFieldValue = this.getAllSortedDistinctIndexFieldValue(measureIndexSucSourceValueList);
        if (CollectionUtils.isEmpty(allSortedDistinctIndexFieldValue)) {
            return super.errorOutput(measureDate, indexCode, measureIndexSucSourceValueList, MeasureExecError.FORMAT_ERROR.getDesc());
        }
        // 获取对照明细配置
        int humanTotal = measureIndexSucSourceValueList.size();
        List<PerformComparisonRatioDetail> performComparisonRatioDetailList = this.getPerformComparisonRatioDetailList(currentMeasureIndex.getComparisonCode(),
                allSortedDistinctIndexFieldValue,
                humanTotal);
        log.info("taskId:{},humanTotal:{},performComparisonRatioDetailList:{}", NpeUtil.getTaskId(processorInput), humanTotal, performComparisonRatioDetailList);
        if (CollectionUtils.isEmpty(performComparisonRatioDetailList)) {
            return super.errorOutput(measureDate, indexCode, measureIndexSucSourceValueList, MeasureExecError.COMPARISON_RANGE_MATCH_ERROR.getDesc());
        }
        if (this.isComparisonRatioDetailError(performComparisonRatioDetailList)) {
            return super.errorOutput(measureDate, indexCode, measureIndexSucSourceValueList, MeasureExecError.COMPARISON_COMPARISON_CONFIG_ERROR.getDesc());
        }
        // 计算
        List<MeasureIndexValue> measureIndexTargetValueList = measureIndexSucSourceValueList.stream()
                .map(measureIndexSourceValue -> {
                    try {
                        return this.calculateIndexTargetValue(measureDate, indexCode, measureIndexSourceValue, performComparisonRatioDetailList);
                    } catch (Exception e) {
                        log.error("error,taskId:{},indexCode:{},measureIndexSourceValue:{},performComparisonRatioDetailList:{}", NpeUtil.getTaskId(processorInput),
                                indexCode, measureIndexSourceValue, performComparisonRatioDetailList, e);
                        return super.errorIndexValue(measureDate, measureIndexSourceValue.getEmployeeNumber(), indexCode, MeasureExecError.PROCESS_ERROR.getDesc());
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        MeasureProcessorOutput processorOutput = new MeasureProcessorOutput();
        processorOutput.setIndexCode(indexCode);
        processorOutput.setMeasureIndexTargetValueList(measureIndexTargetValueList);
        return processorOutput;
    }

    /**
     * 获取对照明细配置
     *
     * @param comparisonCode                   对照配置Code
     * @param allSortedDistinctIndexFieldValue 所有人的指标Value（已排序、已去重）
     * @param humanTotal                       总人数
     * @return List<PerformComparisonRatioDetail>
     */
    private List<PerformComparisonRatioDetail> getPerformComparisonRatioDetailList(String comparisonCode,
                                                                                   List<BigDecimal> allSortedDistinctIndexFieldValue,
                                                                                   int humanTotal) {
        // 读取对照配置
        List<PerformComparisonRatio> performComparisonRatioList = performComparisonRatioDAO.selectByComparisonCode(comparisonCode);
        if (CollectionUtils.isEmpty(performComparisonRatioList)) {
            return null;
        }
        // 获取匹配的对照明细配置
        PerformComparisonRatio performComparisonRatio = this.matchPerformComparisonRatio(humanTotal, performComparisonRatioList);
        if (null == performComparisonRatio) {
            return null;
        }
        String ratioCode = performComparisonRatio.getRatioCode();
        List<PerformComparisonRatioDetail> performComparisonRatioDetailList = performRatioDetailDAO.selectByComparisonCodeAndRatioCode(comparisonCode, ratioCode);
        if (CollectionUtils.isEmpty(performComparisonRatioDetailList)) {
            return null;
        }
        String inputType = performComparisonRatioDetailList.get(0).getInputType();
        // 对照明细配置初始化
        if (inputType.equals(PerformComparisonInputType.MANU.getCode())) {
            this.prepareComparisonRatioWhenManu(performComparisonRatioDetailList, allSortedDistinctIndexFieldValue);
        }
        if (inputType.equals(PerformComparisonInputType.PROPORTION.getCode())) {
            this.prepareComparisonRatioWhenProportion(performComparisonRatioDetailList, humanTotal, allSortedDistinctIndexFieldValue);
        }
        return performComparisonRatioDetailList;
    }

    /**
     * 校验对照明细配置，是否错误
     *
     * @param performComparisonRatioDetailList 对照明细配置
     * @return boolean true 是 false 否
     */
    private boolean isComparisonRatioDetailError(List<PerformComparisonRatioDetail> performComparisonRatioDetailList) {
        return performComparisonRatioDetailList
                .stream()
                .anyMatch(performComparisonRatioDetail -> performComparisonRatioDetail.getDefinitionMin().compareTo(performComparisonRatioDetail.getDefinitionMax()) > 0);
    }

    /**
     * 计算指标结果
     *
     * @param measureDate                      测算日期
     * @param indexCode                        指标Code
     * @param measureIndexSourceValue          指标计算原始值
     * @param performComparisonRatioDetailList 对照明细配置
     * @return MeasureIndexValue 指标计算结果
     */
    private MeasureIndexValue calculateIndexTargetValue(Date measureDate, String indexCode, MeasureIndexValue measureIndexSourceValue, List<PerformComparisonRatioDetail> performComparisonRatioDetailList) {
        MeasureIndexValue measureIndexTargetValue = new MeasureIndexValue();
        measureIndexTargetValue.setAttendanceDate(measureDate);
        measureIndexTargetValue.setEmployeeNumber(measureIndexSourceValue.getEmployeeNumber());
        measureIndexTargetValue.setSuccess(Boolean.FALSE);
        measureIndexTargetValue.setFieldKey(indexCode);
        BigDecimal sourceFieldValue;
        try {
            sourceFieldValue = new BigDecimal(measureIndexSourceValue.getFieldValue());
        } catch (NumberFormatException e) {
            log.warn("is not a number,indexCode:{},fieldValue:{}", indexCode, measureIndexSourceValue.getFieldValue());
            measureIndexTargetValue.setFieldValue(MeasureExecError.FORMAT_ERROR.getDesc());
            return measureIndexTargetValue;
        }
        Optional<PerformComparisonRatioDetail> performComparisonRatioDetailOptional = performComparisonRatioDetailList.stream()
                .filter(performComparisonRatioDetail -> {
                    BigDecimal definitionMin = performComparisonRatioDetail.getDefinitionMin();
                    BigDecimal definitionMax = performComparisonRatioDetail.getDefinitionMax();
                    return BigDecimalUtil.isBetweenAndAllEqual(sourceFieldValue, definitionMin, definitionMax);
                })
                .findFirst();
        if (!performComparisonRatioDetailOptional.isPresent()) {
            measureIndexTargetValue.setFieldValue(MeasureExecError.COMPARISON_COMPARISON_MATCH_ERROR.getDesc());
            return measureIndexTargetValue;
        }
        Boolean success = Boolean.FALSE;
        String targetFieldValue;
        try {
            targetFieldValue = this.calculateIndexValue(sourceFieldValue, performComparisonRatioDetailOptional.get());
            success = Boolean.TRUE;
        } catch (Exception e) {
            log.error("error,indexCode:{}", indexCode, e);
            targetFieldValue = MeasureExecError.PROCESS_ERROR.getDesc();
        }
        measureIndexTargetValue.setSuccess(success);
        measureIndexTargetValue.setFieldValue(targetFieldValue);
        return measureIndexTargetValue;
    }

    /**
     * 计算指标目标值
     *
     * @param sourceFieldValue             指标原始值
     * @param performComparisonRatioDetail 对照明细配置
     * @return String
     */
    private String calculateIndexValue(BigDecimal sourceFieldValue, PerformComparisonRatioDetail performComparisonRatioDetail) {
        BigDecimal definitionMin = performComparisonRatioDetail.getDefinitionMin();
        BigDecimal definitionMax = performComparisonRatioDetail.getDefinitionMax();
        BigDecimal valueMin = performComparisonRatioDetail.getValueMin();
        BigDecimal valueMax = performComparisonRatioDetail.getValueMax();
        if (sourceFieldValue.compareTo(definitionMin) == 0) {
            return BigDecimalUtil.getString(valueMin);
        }
        if (sourceFieldValue.compareTo(definitionMax) == 0) {
            return BigDecimalUtil.getString(valueMax);
        }
        BigDecimal differenceValue = performComparisonRatioDetail.getDifferenceValue();
        return BigDecimalUtil.getString(valueMin.add(differenceValue.multiply(sourceFieldValue.subtract(definitionMin))));
    }

    /**
     * 是否是等差中间值场景
     *
     * @param performComparisonRatioDetailList 对照明细配置
     * @param humanTotal                       总人数
     * @return boolean true 是 false 否
     */
    private boolean isMiddleGradeDifference(List<PerformComparisonRatioDetail> performComparisonRatioDetailList, BigDecimal humanTotal) {
        // 等差逻辑说明：
        //     1）当切分百分比为两段（50%，50%），人数为偶数；或切分百分比非两段时，采用等差计算逻辑；
        //     2）当切分百分比为两段（50%，50%），且人数为奇数时，采用比例中间值计算逻辑。
        final int specialSize = 2;
        if (performComparisonRatioDetailList.size() != specialSize) {
            return false;
        }
        if (BigDecimalUtil.isEvenNumber(humanTotal)) {
            return false;
        }
        return performComparisonRatioDetailList.get(0).getDefinitionMax().compareTo(BigDecimalUtil.HALF_ONE) == 0;
    }

    /**
     * 根据指标总人数，匹配对照适用范围
     *
     * @param humanTotal                 总人数
     * @param performComparisonRatioList 对照系数配置
     * @return List<PerformComparisonRatioDetail> 对照明细配置
     */
    private PerformComparisonRatio matchPerformComparisonRatio(int humanTotal, List<PerformComparisonRatio> performComparisonRatioList) {
        Optional<PerformComparisonRatio> performComparisonRatioOptional = performComparisonRatioList.stream()
                .filter(performComparisonRatio -> {
                    String isAll = performComparisonRatio.getIsAll();
                    if (PerformComparisonIsAll.ALL.getCode().equals(isAll)) {
                        return true;
                    }
                    if (PerformComparisonIsAll.OTHER.getCode().equals(isAll)) {
                        return false;
                    }
                    Integer rangeMin = performComparisonRatio.getRangeMin();
                    Integer rangeMax = performComparisonRatio.getRangeMax();
                    if (rangeMin == null || rangeMax == null) {
                        log.info("performComparisonRatio config error,performComparisonRatio:{}", performComparisonRatio);
                        return false;
                    }
                    return rangeMin <= humanTotal && humanTotal <= rangeMax;
                }).findFirst();
        return performComparisonRatioOptional
                .orElseGet(() ->
                        performComparisonRatioList.stream()
                                .filter(performComparisonRatio -> PerformComparisonIsAll.OTHER.getCode().equals(performComparisonRatio.getIsAll()))
                                .findFirst()
                                .orElse(null));
    }

    /**
     * 获取所有排序好的指标结果
     *
     * @param measureIndexSucSourceValueList 源指标-加工成功
     * @return List<BigDecimal>
     */
    private List<BigDecimal> getAllSortedDistinctIndexFieldValue(List<MeasureIndexValue> measureIndexSucSourceValueList) {
        return measureIndexSucSourceValueList
                .stream()
                .map(measureIndexSourceValue -> {
                    String fieldValue = measureIndexSourceValue.getFieldValue();
                    try {
                        return new BigDecimal(fieldValue);
                    } catch (NumberFormatException e) {
                        log.warn("is not a number,fieldValue:{}", fieldValue, e);
                    } catch (Exception e) {
                        log.error("error,fieldValue:{}", fieldValue, e);
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .distinct()
                .sorted(Comparator.naturalOrder())
                .collect(Collectors.toList());
    }

    /**
     * 初始化对照明细-手动录入
     *
     * @param performComparisonRatioDetailList 对照明细配置
     * @param allSortedDistinctIndexFieldValue 所有人的指标Value（已排序、已去重）
     */
    private void prepareComparisonRatioWhenManu(List<PerformComparisonRatioDetail> performComparisonRatioDetailList, List<BigDecimal> allSortedDistinctIndexFieldValue) {
        this.replaceComparisonRatioConfigWhenManu(performComparisonRatioDetailList, allSortedDistinctIndexFieldValue);
    }

    /**
     * 初始化对照明细-比例录入
     *
     * @param performComparisonRatioDetailList 对照明细配置
     * @param humanTotal                       总人数
     * @param allSortedDistinctIndexFieldValue 所有人的指标Value（已排序、已去重）
     */
    private void prepareComparisonRatioWhenProportion(List<PerformComparisonRatioDetail> performComparisonRatioDetailList,
                                                      int humanTotal,
                                                      List<BigDecimal> allSortedDistinctIndexFieldValue) {
        this.prepareComparisonRatioConfigWhenProportion(performComparisonRatioDetailList, new BigDecimal(humanTotal));
        this.replaceComparisonRatioConfigWhenProportion(performComparisonRatioDetailList, allSortedDistinctIndexFieldValue);
    }

    /**
     * 初始化对照明细-比例录入
     *
     * @param performComparisonRatioDetailList 对照明细配置
     * @param humanTotal                       总人数
     */
    private void prepareComparisonRatioConfigWhenProportion(List<PerformComparisonRatioDetail> performComparisonRatioDetailList, BigDecimal humanTotal) {
        // MiddleGradeDifference
        performComparisonRatioDetailList.sort(Comparator.comparing(PerformComparisonRatioDetail::getDetailReorder));
        boolean isMiddleGradeDifference = this.isMiddleGradeDifference(performComparisonRatioDetailList, humanTotal);
        if (isMiddleGradeDifference) {
            PerformComparisonRatioDetail first = performComparisonRatioDetailList.get(0);
            PerformComparisonRatioDetail third = performComparisonRatioDetailList.get(1);
            BigDecimal firstDefinition = first.getDefinitionMax().multiply(humanTotal);
            // first
            first.setDetailReorder(1);
            first.setInputType(PerformComparisonInputType.MANU.getCode());
            first.setDefinitionMin(BigDecimal.ONE);
            first.setDefinitionMax(firstDefinition.setScale(0, RoundingMode.DOWN));
            //  middle cal
            BigDecimal middleDefinition = firstDefinition.setScale(0, RoundingMode.UP);
            BigDecimal middleValue = (first.getValueMax().add(third.getValueMin())).divide(BigDecimalUtil.TWO, 6, RoundingMode.HALF_UP);
            // third
            third.setDetailReorder(3);
            third.setInputType(PerformComparisonInputType.MANU.getCode());
            third.setDefinitionMin(middleDefinition.add(BigDecimal.ONE));
            third.setDefinitionMax(humanTotal);
            // middle
            PerformComparisonRatioDetail middle = new PerformComparisonRatioDetail();
            middle.setDetailReorder(2);
            middle.setInputType(PerformComparisonInputType.MANU.getCode());
            middle.setDefinitionMin(middleDefinition);
            middle.setDefinitionMax(middleDefinition);
            middle.setValueMin(middleValue);
            middle.setValueMax(middleValue);
            // sort
            performComparisonRatioDetailList.add(middle);
            performComparisonRatioDetailList.sort(Comparator.comparing(PerformComparisonRatioDetail::getDetailReorder));
            log.info("MiddleGrade,performComparisonRatioDetailList:{}", performComparisonRatioDetailList);
            return;
        }
        // normal
        performComparisonRatioDetailList.forEach(performComparisonRatioDetail -> {
            Integer detailReorder = performComparisonRatioDetail.getDetailReorder();
            BigDecimal definitionMin = performComparisonRatioDetail.getDefinitionMin();
            BigDecimal definitionMax = performComparisonRatioDetail.getDefinitionMax();
            performComparisonRatioDetail.setDefinitionMax(definitionMax.multiply(humanTotal).setScale(0, RoundingMode.DOWN));
            if (BigDecimal.ONE.intValue() == detailReorder) {
                performComparisonRatioDetail.setDefinitionMin(BigDecimal.ONE);
                return;
            }
            performComparisonRatioDetail.setDefinitionMin(definitionMin.multiply(humanTotal).setScale(0, RoundingMode.DOWN).add(BigDecimal.ONE));
        });
    }

    /**
     * 对照定义域替换为实际数据范围
     *
     * @param performComparisonRatioDetailList 对照明细配置
     * @param allSortedDistinctIndexFieldValue 所有人的指标Value（已排序、已去重）
     */
    private void replaceComparisonRatioConfigWhenManu(List<PerformComparisonRatioDetail> performComparisonRatioDetailList, List<BigDecimal> allSortedDistinctIndexFieldValue) {
        performComparisonRatioDetailList.forEach(performComparisonRatioDetail -> {
            BigDecimal definitionMin = performComparisonRatioDetail.getDefinitionMin();
            BigDecimal definitionMax = performComparisonRatioDetail.getDefinitionMax();
            List<BigDecimal> matchFieldValue = allSortedDistinctIndexFieldValue.stream()
                    .filter(fieldValue -> BigDecimalUtil.isBetweenAndFrontEqual(fieldValue, definitionMin, definitionMax))
                    .sorted(Comparator.naturalOrder())
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(matchFieldValue)) {
                performComparisonRatioDetail.setDefinitionMin(matchFieldValue.get(0));
                performComparisonRatioDetail.setDefinitionMax(matchFieldValue.get(matchFieldValue.size() - 1));
            }
            performComparisonRatioDetail.setDifferenceValue(BigDecimalUtil.arithmeticOfDifference(performComparisonRatioDetail.getDefinitionMin(),
                    performComparisonRatioDetail.getDefinitionMax(),
                    performComparisonRatioDetail.getValueMin(),
                    performComparisonRatioDetail.getValueMax()));
        });
    }

    /**
     * 对照定义域替换为实际数据范围
     *
     * @param performComparisonRatioDetailList 对照明细配置
     * @param allSortedDistinctIndexFieldValue 所有人的指标Value（已排序、已去重）
     */
    private void replaceComparisonRatioConfigWhenProportion(List<PerformComparisonRatioDetail> performComparisonRatioDetailList, List<BigDecimal> allSortedDistinctIndexFieldValue) {
        performComparisonRatioDetailList.forEach(performComparisonRatioDetail -> {
            BigDecimal definitionMin = performComparisonRatioDetail.getDefinitionMin();
            BigDecimal definitionMax = performComparisonRatioDetail.getDefinitionMax();
            List<BigDecimal> matchFieldValue = allSortedDistinctIndexFieldValue.stream()
                    .filter(fieldValue -> BigDecimalUtil.isBetweenAndAllEqual(fieldValue, definitionMin, definitionMax))
                    .sorted(Comparator.naturalOrder())
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(matchFieldValue)) {
                performComparisonRatioDetail.setDefinitionMin(matchFieldValue.get(0));
                performComparisonRatioDetail.setDefinitionMax(matchFieldValue.get(matchFieldValue.size() - 1));
            }
            performComparisonRatioDetail.setDifferenceValue(BigDecimalUtil.arithmeticOfDifference(performComparisonRatioDetail.getDefinitionMin(),
                    performComparisonRatioDetail.getDefinitionMax(),
                    performComparisonRatioDetail.getValueMin(),
                    performComparisonRatioDetail.getValueMax()));
        });
    }

}
