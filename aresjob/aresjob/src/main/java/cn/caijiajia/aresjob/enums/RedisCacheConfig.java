package cn.caijiajia.aresjob.enums;

import cn.caijiajia.aresjob.constant.RedisCacheKey;
import lombok.Getter;

import java.util.concurrent.TimeUnit;

/**
 * RedisCacheKey
 *
 * @author shijianpeng
 */
@Getter
public enum RedisCacheConfig {
    /**
     * Redis Cache
     *
     * @link cn.caijiajia.themis.domain.constant.RedisCacheKey 缓存Code写在这里，便于@Cacheable注解使用
     */
    TENANT_CASE_ASSIST_DISTRIBUTE_RESULT(RedisCacheKey.TENANT_CASE_ASSIST_DISTRIBUTE_RESULT, 10L, TimeUnit.HOURS, "租户协催分案记录信息"),
    ;

    private final String code;
    private final Long expire;
    private final TimeUnit timeUnit;
    private final String desc;

    RedisCacheConfig(String code, Long expire, TimeUnit timeUnit, String desc) {
        this.code = code;
        this.expire = expire;
        this.timeUnit = timeUnit;
        this.desc = desc;
    }

}
