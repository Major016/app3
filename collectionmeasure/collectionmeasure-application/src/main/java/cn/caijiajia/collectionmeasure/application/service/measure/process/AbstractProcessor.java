package cn.caijiajia.collectionmeasure.application.service.measure.process;

import cn.caijiajia.collectionmeasure.application.manager.measure.MeasureCalculateManger;
import cn.caijiajia.collectionmeasure.application.utils.NpeUtil;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexTreeVo;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexValue;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureTask;
import cn.caijiajia.collectionmeasure.domain.measure.input.MeasureProcessorInput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureProcessorOutput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureReaderOutput;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 计算处理抽象
 *
 * @author shijianpeng
 */
@Slf4j
public abstract class AbstractProcessor {
    @Resource
    private MeasureCalculateManger measureCalculateManger;

    /**
     * 是否支持
     *
     * @param processorInput input
     * @return boolean true 是 false 否
     */
    public abstract boolean isSupport(MeasureProcessorInput processorInput);

    /**
     * 计算处理
     *
     * @param processorInput input
     * @return MeasureProcessorOutput output
     */
    public MeasureProcessorOutput process(MeasureProcessorInput processorInput) {
        MeasureProcessorOutput processorOutput = this.doProcess(processorInput);
        return this.doProcessAfter(processorInput, processorOutput);
    }

    /**
     * 计算处理-后置
     *
     * @param processorInput  input
     * @param processorOutput output
     * @return MeasureProcessorOutput output
     */
    private MeasureProcessorOutput doProcessAfter(MeasureProcessorInput processorInput, MeasureProcessorOutput processorOutput) {
        // 已圈到的人，但是指标计算错误，则继承源指标错误值，返回到计算结果
        List<MeasureReaderOutput> readerOutputList = processorInput.getReaderOutputList();
        if (CollectionUtils.isEmpty(readerOutputList)) {
            return processorOutput;
        }
        String indexCode = processorOutput.getIndexCode();
        if (StringUtils.isBlank(indexCode)) {
            log.info("indexCode is blank,taskId:{},currentMeasureIndex:{}", NpeUtil.getTaskId(processorInput), processorInput.getCurrentMeasureIndex());
            return processorOutput;
        }
        List<MeasureIndexValue> measureIndexTargetValueList = processorOutput.getMeasureIndexTargetValueList() == null ? new ArrayList<>() : new ArrayList<>(processorOutput.getMeasureIndexTargetValueList());
        MeasureTask measureTask = processorInput.getMeasureTask();
        Date measureDate = measureTask.getMeasureDate();
        List<String> sucEmployeeNumberList = measureIndexTargetValueList.stream().map(MeasureIndexValue::getEmployeeNumber).collect(Collectors.toList());
        measureIndexTargetValueList.addAll(measureCalculateManger.getErrorMeasureIndexValue(measureDate, indexCode, sucEmployeeNumberList, readerOutputList));
        processorOutput.setMeasureIndexTargetValueList(measureIndexTargetValueList);
        return processorOutput;
    }

    /**
     * 计算处理
     *
     * @param processorInput input
     * @return MeasureProcessorOutput output
     */
    public abstract MeasureProcessorOutput doProcess(MeasureProcessorInput processorInput);

    /**
     * 是否支持
     *
     * @param processorInput input
     * @return boolean true 是 false 否
     */
    protected boolean isSingleMeasureIndexInputError(MeasureProcessorInput processorInput) {
        List<MeasureReaderOutput> readerOutputList = processorInput.getReaderOutputList();
        if (CollectionUtils.isEmpty(readerOutputList)) {
            log.info("readerOutputList is empty,processorInput:{}", processorInput);
            return true;
        }
        // 仅支持嵌套一个指标
        MeasureReaderOutput readerOutput = readerOutputList.get(0);
        if (CollectionUtils.isEmpty(readerOutput.getMeasureIndexSucSourceValueList())) {
            log.info("readerOutput is empty,processorInput:{}", processorInput);
            return true;
        }
        return false;
    }

    /**
     * 指标计算错误处理
     *
     * @param measureDate                 测算日期
     * @param targetIndexCode             指标目标Code
     * @param measureIndexSourceValueList 指标原始值
     * @param errorMsg                    错误信息
     * @return MeasureProcessorOutput
     */
    protected MeasureProcessorOutput errorOutput(Date measureDate, String targetIndexCode, List<MeasureIndexValue> measureIndexSourceValueList, String errorMsg) {
        List<MeasureIndexValue> measureIndexTargetValueList = this.errorIndexValue(measureDate, targetIndexCode, measureIndexSourceValueList, errorMsg);
        MeasureProcessorOutput processorOutput = new MeasureProcessorOutput();
        processorOutput.setIndexCode(targetIndexCode);
        processorOutput.setMeasureIndexTargetValueList(measureIndexTargetValueList);
        return processorOutput;
    }

    /**
     * 指标计算错误处理
     *
     * @param measureDate                 测算日期
     * @param targetIndexCode             指标目标Code
     * @param measureIndexSourceValueList 指标原始值
     * @param errorMsg                    错误信息
     * @return List<MeasureIndexValue>
     */
    protected List<MeasureIndexValue> errorIndexValue(Date measureDate, String targetIndexCode, List<MeasureIndexValue> measureIndexSourceValueList, String errorMsg) {
        return measureIndexSourceValueList.stream()
                .map(measureIndexSourceValue -> this.errorIndexValue(measureDate, measureIndexSourceValue.getEmployeeNumber(), targetIndexCode, errorMsg))
                .collect(Collectors.toList());
    }

    /**
     * 指标计算错误处理
     *
     * @param measureDate     测算日期
     * @param employeeNumber  员工工号
     * @param targetIndexCode 指标目标Code
     * @param errorMsg        错误信息
     * @return List<MeasureIndexValue>
     */
    protected MeasureIndexValue errorIndexValue(Date measureDate, String employeeNumber, String targetIndexCode, String errorMsg) {
        MeasureIndexValue measureIndexTargetValue = new MeasureIndexValue();
        measureIndexTargetValue.setAttendanceDate(measureDate);
        measureIndexTargetValue.setEmployeeNumber(employeeNumber);
        measureIndexTargetValue.setSuccess(Boolean.FALSE);
        measureIndexTargetValue.setFieldKey(targetIndexCode);
        measureIndexTargetValue.setFieldValue(errorMsg);
        return measureIndexTargetValue;
    }

    /**
     * 空输出
     *
     * @param processorInput input
     * @return MeasureProcessorOutput
     */
    protected MeasureProcessorOutput emptyProcessorOutput(MeasureProcessorInput processorInput) {
        MeasureIndexTreeVo currentMeasureIndex = processorInput.getCurrentMeasureIndex();
        MeasureProcessorOutput processorOutput = new MeasureProcessorOutput();
        processorOutput.setIndexCode(currentMeasureIndex.getIndexCode());
        processorOutput.setMeasureIndexTargetValueList(Collections.emptyList());
        return processorOutput;
    }

}
