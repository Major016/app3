package cn.caijiajia.collectionmeasure.application.manager.measure;

import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexValue;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureReaderOutput;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * MeasureCalculateManger
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class MeasureCalculateManger {

    /**
     * 取交集后的员工号
     *
     * @param employeeNumbers       指定员工号
     * @param otherReaderOutputList 衍生指标读取指标值
     * @return List<String> 交集后的员工号
     */
    public List<String> intersectionSucEmployeeNumber(List<String> employeeNumbers, List<MeasureReaderOutput> otherReaderOutputList) {
        // 多指标
        List<List<MeasureIndexValue>> otherMeasureIndexValueList = otherReaderOutputList.stream()
                .map(otherReaderOutput -> Optional.ofNullable(otherReaderOutput.getMeasureIndexSucSourceValueList()).orElse(Collections.emptyList()))
                .collect(Collectors.toList());
        return this.intersectionEmployeeNumber(employeeNumbers, otherMeasureIndexValueList);
    }

    /**
     * 取交集后的员工号
     *
     * @param employeeNumbers       指定员工号
     * @param otherReaderOutputList 衍生指标读取指标值
     * @return List<String> 交集后的员工号
     */
    public List<String> intersectionAllEmployeeNumber(List<String> employeeNumbers, List<MeasureReaderOutput> otherReaderOutputList) {
        // 多指标
        List<List<MeasureIndexValue>> otherMeasureIndexValueList = otherReaderOutputList.stream()
                .map(otherReaderOutput -> {
                    List<MeasureIndexValue> measureIndexSucSourceValueList = Optional.ofNullable(otherReaderOutput.getMeasureIndexSucSourceValueList()).orElse(Collections.emptyList());
                    List<MeasureIndexValue> measureIndexErrorSourceValueList = Optional.ofNullable(otherReaderOutput.getMeasureIndexErrorSourceValueList()).orElse(Collections.emptyList());
                    List<MeasureIndexValue> measureIndexValueList = new ArrayList<>();
                    measureIndexValueList.addAll(measureIndexSucSourceValueList);
                    measureIndexValueList.addAll(measureIndexErrorSourceValueList);
                    return measureIndexValueList;
                })
                .collect(Collectors.toList());
        return this.intersectionEmployeeNumber(employeeNumbers, otherMeasureIndexValueList);
    }

    /**
     * 获取错误指标Code
     *
     * @param measureDate           测算日期
     * @param indexCode             指标Code
     * @param sucEmployeeNumberList 成功的员工指标
     * @param readerOutputList      readerOutputList
     * @return List<MeasureIndexValue>
     */
    public List<MeasureIndexValue> getErrorMeasureIndexValue(Date measureDate, String indexCode, List<String> sucEmployeeNumberList, List<MeasureReaderOutput> readerOutputList) {
        List<String> allEmployeeNumberList = this.intersectionAllEmployeeNumber(null, readerOutputList);
        if (CollectionUtils.isEmpty(allEmployeeNumberList)) {
            return Collections.emptyList();
        }
        // 移除成功的
        allEmployeeNumberList.removeAll(sucEmployeeNumberList);
        if (CollectionUtils.isEmpty(allEmployeeNumberList)) {
            return Collections.emptyList();
        }
        // 合并错误
        Map<String, Set<String>> employeeNumberAndFieldValueMap = readerOutputList.stream()
                // 取出错误的指标
                .map(MeasureReaderOutput::getMeasureIndexErrorSourceValueList)
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                // 按照员工工号合并，并且使用Set去重复，确保重复原因不要在继承
                .collect(Collectors.groupingBy(MeasureIndexValue::getEmployeeNumber, Collectors.mapping(MeasureIndexValue::getFieldValue, Collectors.toSet())));
        return allEmployeeNumberList.stream()
                .map(employeeNumber -> {
                    MeasureIndexValue measureIndexTargetValue = new MeasureIndexValue();
                    measureIndexTargetValue.setAttendanceDate(measureDate);
                    measureIndexTargetValue.setEmployeeNumber(employeeNumber);
                    measureIndexTargetValue.setSuccess(Boolean.FALSE);
                    measureIndexTargetValue.setFieldKey(indexCode);
                    // 合并错误原因
                    measureIndexTargetValue.setFieldValue(StringUtils.join(employeeNumberAndFieldValueMap.get(employeeNumber), Constants.SEMICOLON_EN));
                    return measureIndexTargetValue;
                })
                .collect(Collectors.toList());
    }

    /**
     * 处理指标输入数据
     *
     * @param measureReaderOutputList measureReaderOutputList
     * @return Map<String, Map < String, String>>
     */
    public Map<String, Map<String, String>> getIndexCodeEmployeeNumberFieldValueMap(List<MeasureReaderOutput> measureReaderOutputList) {
        // indexCode, List<MeasureIndexValue>
        Map<String, List<MeasureIndexValue>> measureIndexSourceValueByIndexCode = measureReaderOutputList.stream()
                .collect(Collectors.toMap(MeasureReaderOutput::getIndexCode,
                        readerOutput -> Optional.ofNullable(readerOutput.getMeasureIndexSucSourceValueList()).orElse(Collections.emptyList()),
                        (k1, k2) -> k2));
        // indexCode, employeeNumber, fieldValue
        return measureIndexSourceValueByIndexCode.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream()
                                .collect(Collectors.toMap(
                                        MeasureIndexValue::getEmployeeNumber,
                                        MeasureIndexValue::getFieldValue,
                                        (k1, k2) -> k2
                                )),
                        (k1, k2) -> k2
                ));
    }

    /**
     * 取交集后的员工号
     *
     * @param employeeNumbers            指定员工号
     * @param otherMeasureIndexValueList 衍生指标读取指标值
     * @return List<String> 交集后的员工号
     */
    private List<String> intersectionEmployeeNumber(List<String> employeeNumbers, List<List<MeasureIndexValue>> otherMeasureIndexValueList) {
        List<String> otherEmployeeNumbers = otherMeasureIndexValueList.get(0).stream().map(MeasureIndexValue::getEmployeeNumber).collect(Collectors.toList());
        otherMeasureIndexValueList.forEach(otherMeasureIndexValue -> {
            List<String> tempEmployeeNumbers = otherMeasureIndexValue.stream().map(MeasureIndexValue::getEmployeeNumber).collect(Collectors.toList());
            log.info("intersectionEmployeeNumber,tempEmployeeNumbers:{}", tempEmployeeNumbers);
            otherEmployeeNumbers.retainAll(tempEmployeeNumbers);
        });
        if (CollectionUtils.isNotEmpty(employeeNumbers)) {
            log.info("intersectionEmployeeNumbers,otherEmployeeNumbers:{},employeeNumbers:{}", otherEmployeeNumbers, employeeNumbers);
            otherEmployeeNumbers.retainAll(employeeNumbers);
        }
        log.info("intersectionEmployeeNumbers,otherEmployeeNumbers:{}", otherEmployeeNumbers);
        return otherEmployeeNumbers;
    }
}
