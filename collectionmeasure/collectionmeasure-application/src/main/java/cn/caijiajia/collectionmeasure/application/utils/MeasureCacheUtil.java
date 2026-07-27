package cn.caijiajia.collectionmeasure.application.utils;

import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.RedisCacheKey;

/**
 * MeasureCacheUtil
 *
 * @author shijianpeng
 */
public class MeasureCacheUtil {

    /**
     * redis key = fix String + taskId + indexCode
     *
     * @param redisCacheKey redisCacheKey
     * @param taskId        任务Id
     * @param indexCode     指标Code
     * @return String
     */
    public static String getIndexTargetValueCacheKey(RedisCacheKey redisCacheKey, String taskId, String indexCode) {
        return String.join(Constants.COLON_EN, redisCacheKey.getCode(), taskId, indexCode);
    }

}
