package cn.caijiajia.collectionmeasure.application.service.measure.process.impl;

import cn.caijiajia.collectionmeasure.application.service.measure.process.AbstractProcessor;
import cn.caijiajia.collectionmeasure.application.utils.NpeUtil;
import cn.caijiajia.collectionmeasure.domain.enums.IndexProcessTypeEnum;
import cn.caijiajia.collectionmeasure.domain.enums.MeasureExecError;
import cn.caijiajia.collectionmeasure.domain.enums.RankingTypeEnum;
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
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 排名加工
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class RankProcessor extends AbstractProcessor {

    @Override
    public boolean isSupport(MeasureProcessorInput processorInput) {
        return IndexProcessTypeEnum.CUSTOM_PM.name().equals(processorInput.getCurrentMeasureIndex().getProcessType());
    }

    @Override
    public MeasureProcessorOutput doProcess(MeasureProcessorInput processorInput) {
        if (super.isSingleMeasureIndexInputError(processorInput)) {
            return super.emptyProcessorOutput(processorInput);
        }
        MeasureTask measureTask = processorInput.getMeasureTask();
        Date measureDate = measureTask.getMeasureDate();
        MeasureIndexTreeVo currentMeasureIndex = processorInput.getCurrentMeasureIndex();
        String indexCode = currentMeasureIndex.getIndexCode();
        List<MeasureReaderOutput> readerOutputList = processorInput.getReaderOutputList();
        // 排名指标仅支持嵌套一个指标
        MeasureReaderOutput readerOutput = readerOutputList.get(0);
        List<MeasureIndexValue> measureIndexSucSourceValueList = readerOutput.getMeasureIndexSucSourceValueList();
        if (CollectionUtils.isEmpty(measureIndexSucSourceValueList)) {
            return super.emptyProcessorOutput(processorInput);
        }
        String rankType = currentMeasureIndex.getRankType();
        List<MeasureIndexValue> measureIndexTargetValueList;
        try {
            measureIndexTargetValueList = this.rank(measureDate, indexCode, rankType, measureIndexSucSourceValueList);
        } catch (NumberFormatException e) {
            log.warn("is not a number,taskId:{},indexCode:{}", NpeUtil.getTaskId(processorInput), indexCode, e);
            return super.errorOutput(measureDate, indexCode, measureIndexSucSourceValueList, MeasureExecError.FORMAT_ERROR.getDesc());
        }
        MeasureProcessorOutput processorOutput = new MeasureProcessorOutput();
        processorOutput.setIndexCode(indexCode);
        processorOutput.setMeasureIndexTargetValueList(measureIndexTargetValueList);
        return processorOutput;
    }

    /**
     * 排名
     *
     * @param measureDate                    测算日期
     * @param indexCode                      指标Code
     * @param rankType                       排名类型
     * @param measureIndexSucSourceValueList 指标Value-加工正常
     * @return List<MeasureIndexValue>
     */
    private List<MeasureIndexValue> rank(Date measureDate, String indexCode, String rankType, List<MeasureIndexValue> measureIndexSucSourceValueList) {
        if (RankingTypeEnum.RANK_ASC.getCode().equals(rankType)) {
            List<MeasureIndexValue> measureIndexTargetValueList = measureIndexSucSourceValueList.stream()
                    .sorted(Comparator.comparing(measureIndexValue -> {
                                String fieldValue = measureIndexValue.getFieldValue();
                                if (StringUtils.isBlank(fieldValue)) {
                                    return null;
                                }
                                return new BigDecimal(fieldValue);
                            },
                            Comparator.nullsLast(BigDecimal::compareTo)))
                    .collect(Collectors.toList());
            return this.assembleMeasureIndexTargetValue(measureDate, indexCode, measureIndexTargetValueList);
        }
        if (RankingTypeEnum.RANK_DESC.getCode().equals(rankType)) {
            List<MeasureIndexValue> measureIndexTargetValueList = measureIndexSucSourceValueList.stream()
                    .sorted(Comparator.comparing(measureIndexValue -> {
                                String fieldValue = measureIndexValue.getFieldValue();
                                if (StringUtils.isBlank(fieldValue)) {
                                    return null;
                                }
                                return new BigDecimal(fieldValue);
                            },
                            Comparator.nullsLast(BigDecimal::compareTo).reversed()))
                    .collect(Collectors.toList());
            return this.assembleMeasureIndexTargetValue(measureDate, indexCode, measureIndexTargetValueList);
        }
        throw new CjjClientException(ResponseCode.UN_SUPPORT_ERROR.getCode(), ResponseCode.UN_SUPPORT_ERROR.getMsg());
    }

    /**
     * 组装指标计算结果
     *
     * @param measureDate                    测算日期
     * @param indexCode                      指标Code
     * @param measureIndexSucSourceValueList 源指标-加工成功
     * @return List<MeasureIndexValue>
     */
    private List<MeasureIndexValue> assembleMeasureIndexTargetValue(Date measureDate, String indexCode, List<MeasureIndexValue> measureIndexSucSourceValueList) {
        List<MeasureIndexValue> measureIndexTargetValueList = new ArrayList<>(measureIndexSucSourceValueList.size());
        int rank = 0;
        String currentFieldValue = null;
        for (int index = 0; index < measureIndexSucSourceValueList.size(); index++) {
            MeasureIndexValue measureIndexSourceValue = measureIndexSucSourceValueList.get(index);
            // 更新排名
            if (!Objects.equals(currentFieldValue, measureIndexSourceValue.getFieldValue())) {
                rank = rank == index ? rank + 1 : index + 1;
                currentFieldValue = measureIndexSourceValue.getFieldValue();
            }
            // 组装指标计算结果
            MeasureIndexValue measureIndexTargetValue = new MeasureIndexValue();
            measureIndexTargetValue.setAttendanceDate(measureDate);
            measureIndexTargetValue.setEmployeeNumber(measureIndexSourceValue.getEmployeeNumber());
            measureIndexTargetValue.setSuccess(Boolean.TRUE);
            measureIndexTargetValue.setFieldKey(indexCode);
            measureIndexTargetValue.setFieldValue(String.valueOf(rank));
            measureIndexTargetValueList.add(measureIndexTargetValue);
        }
        return measureIndexTargetValueList;
    }

}
