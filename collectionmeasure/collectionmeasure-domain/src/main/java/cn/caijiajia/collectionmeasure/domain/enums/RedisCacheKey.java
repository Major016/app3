package cn.caijiajia.collectionmeasure.domain.enums;

import java.util.concurrent.TimeUnit;

/**
 * RedisCacheKey
 *
 * @author shijianpeng
 */
public enum RedisCacheKey {
    /**
     * Redis Cache
     */
    PLAN_PROCESS_RESULT("COLLECTION_MEASURE_PLAN_PROCESS_RESULT_CACHE", 12L, TimeUnit.HOURS, "实跑结果"),
    PLAN_TRAIL_PROCESS_RESULT("COLLECTION_MEASURE_PLAN_TRAIL_PROCESS_RESULT_CACHE", 12L, TimeUnit.HOURS, "试跑结果"),
    FEE_TYPE_INFO("COLLECTION_MEASURE_FEE_TYPE_INFO_CACHE", 1L, TimeUnit.HOURS, "费用类型"),
    FEE_PRICE_INFO("COLLECTION_MEASURE_FEE_PRICE_INFO_CACHE", 15L, TimeUnit.MINUTES, "费用单价"),
    ;

    private final String code;
    private final Long expire;
    private final TimeUnit timeUnit;
    private final String desc;

    RedisCacheKey(String code, Long expire, TimeUnit timeUnit, String desc) {
        this.code = code;
        this.expire = expire;
        this.timeUnit = timeUnit;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public Long getExpire() {
        return expire;
    }

    public TimeUnit getTimeUnit() {
        return timeUnit;
    }

    public String getDesc() {
        return desc;
    }
}
