package cn.caijiajia.collectionmeasure.application.service.measure.read.impl;

import cn.caijiajia.collectionmeasure.application.service.measure.read.AbstractReader;
import cn.caijiajia.collectionmeasure.application.utils.MeasureCacheUtil;
import cn.caijiajia.collectionmeasure.application.utils.NpeUtil;
import cn.caijiajia.collectionmeasure.domain.enums.IndexSourceEnum;
import cn.caijiajia.collectionmeasure.domain.enums.MeasureType;
import cn.caijiajia.collectionmeasure.domain.enums.RedisCacheKey;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexValue;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureTask;
import cn.caijiajia.collectionmeasure.domain.measure.input.MeasureReaderInput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureReaderOutput;
import cn.caijiajia.redis.client.IRedisClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * RedisReader
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class RedisReader extends AbstractReader {
    @Resource(name = "stringObjectRedis")
    private IRedisClient<String, List<MeasureIndexValue>> stringObjectRedisClient;

    @Override
    public boolean isSupport(MeasureReaderInput readerInput) {
        return IndexSourceEnum.SYSTEM.getCode().equals(readerInput.getIndexSource());
    }

    @Override
    public MeasureReaderOutput read(MeasureReaderInput readerInput) {
        String indexCode = readerInput.getIndexCode();
        MeasureReaderOutput readerOutput = new MeasureReaderOutput();
        readerOutput.setIndexCode(indexCode);
        // 圈人
        List<String> employeeNumberList = super.getEmployeeNumber(readerInput);
        if (CollectionUtils.isEmpty(employeeNumberList)) {
            log.info("can't read employee number,taskId:{},indexCode:{},readerInput:{}", NpeUtil.getTaskId(readerInput), indexCode, readerInput);
            readerOutput.setMeasureIndexSucSourceValueList(Collections.emptyList());
            readerOutput.setMeasureIndexErrorSourceValueList(Collections.emptyList());
            return readerOutput;
        }
        // 当前层范围限制的员工，与子集指标结果取交集
        List<MeasureIndexValue> measureIndexSourceValueList = this.getMeasureIndexSourceValueList(readerInput);
        List<MeasureIndexValue> measureIndexSucSourceValueList = new ArrayList<>();
        List<MeasureIndexValue> measureIndexErrorSourceValueList = new ArrayList<>();
        measureIndexSourceValueList.stream()
                .filter(measureIndexValue -> employeeNumberList.contains(measureIndexValue.getEmployeeNumber()))
                .forEach(measureIndexValue -> {
                    if (measureIndexValue.getSuccess()) {
                        measureIndexSucSourceValueList.add(measureIndexValue);
                        return;
                    }
                    measureIndexErrorSourceValueList.add(measureIndexValue);
                });
        readerOutput.setMeasureIndexSucSourceValueList(measureIndexSucSourceValueList);
        readerOutput.setMeasureIndexErrorSourceValueList(measureIndexErrorSourceValueList);
        return readerOutput;
    }

    /**
     * 读取衍生指标结果
     *
     * @param readerInput readerInput
     * @return List<MeasureIndexValue>
     */
    private List<MeasureIndexValue> getMeasureIndexSourceValueList(MeasureReaderInput readerInput) {
        MeasureTask measureTask = readerInput.getMeasureTask();
        String taskId = measureTask.getTaskId();
        boolean isTrail = MeasureType.TRIAL.equals(measureTask.getMeasureType());
        String indexCode = readerInput.getIndexCode();
        RedisCacheKey redisCacheKey = isTrail ? RedisCacheKey.PLAN_TRAIL_PROCESS_RESULT : RedisCacheKey.PLAN_PROCESS_RESULT;
        // redis key
        String key = MeasureCacheUtil.getIndexTargetValueCacheKey(redisCacheKey, taskId, indexCode);
        return Optional.ofNullable(stringObjectRedisClient.get(key)).orElse(Collections.emptyList());
    }

}
