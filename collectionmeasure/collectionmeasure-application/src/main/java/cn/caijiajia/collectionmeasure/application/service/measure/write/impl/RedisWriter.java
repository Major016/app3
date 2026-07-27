package cn.caijiajia.collectionmeasure.application.service.measure.write.impl;

import cn.caijiajia.collectionmeasure.application.service.measure.write.AbstractWriter;
import cn.caijiajia.collectionmeasure.application.utils.MeasureCacheUtil;
import cn.caijiajia.collectionmeasure.domain.enums.MeasureType;
import cn.caijiajia.collectionmeasure.domain.enums.RedisCacheKey;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexValue;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureTask;
import cn.caijiajia.collectionmeasure.domain.measure.input.MeasureWriterInput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureProcessorOutput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureWriterOutput;
import cn.caijiajia.redis.client.IRedisClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * RedisWriter
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class RedisWriter extends AbstractWriter {
    @Resource(name = "stringObjectRedis")
    private IRedisClient<String, Object> stringObjectRedisClient;

    /**
     * 是否支持
     *
     * @param writerInput writerInput
     * @return boolean true 是 false 否
     */
    @Override
    public boolean isSupport(MeasureWriterInput writerInput) {
        return true;
    }

    /**
     * 写入指标计算结果
     *
     * @param writerInput writerInput
     * @return MeasureWriterOutput output
     */
    @Override
    public MeasureWriterOutput write(MeasureWriterInput writerInput) {
        MeasureTask measureTask = writerInput.getMeasureTask();
        String taskId = measureTask.getTaskId();
        boolean isTrail = MeasureType.TRIAL.equals(measureTask.getMeasureType());
        MeasureProcessorOutput processorOutput = writerInput.getProcessorOutput();
        String indexCode = processorOutput.getIndexCode();
        // 入Redis
        List<MeasureIndexValue> measureIndexValueList = Optional.ofNullable(processorOutput.getMeasureIndexTargetValueList()).orElse(Collections.emptyList());
        RedisCacheKey redisCacheKey = isTrail ? RedisCacheKey.PLAN_TRAIL_PROCESS_RESULT : RedisCacheKey.PLAN_PROCESS_RESULT;
        // redis key
        String key = MeasureCacheUtil.getIndexTargetValueCacheKey(redisCacheKey, taskId, indexCode);
        stringObjectRedisClient.set(key, measureIndexValueList);
        stringObjectRedisClient.getRedisOps().expire(key, redisCacheKey.getExpire(), redisCacheKey.getTimeUnit());
        MeasureWriterOutput writerOutput = new MeasureWriterOutput();
        writerOutput.setSuccess(Boolean.TRUE);
        return writerOutput;
    }
}
