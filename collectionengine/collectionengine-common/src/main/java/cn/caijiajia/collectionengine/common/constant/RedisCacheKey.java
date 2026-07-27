package cn.caijiajia.collectionengine.common.constant;

/**
 * RedisCacheKey
 *
 * @author shijianpeng
 */
public interface RedisCacheKey {
    /**
     * 规则码上限拦截缓存
     */
    String RULE_CODE_UPPER_LIMIT = ServiceConstant.SERVICE_NAME + "_rule_code_upper_limit";
    /**
     * 规则码计次缓存
     */
    String RULE_CODE_STRATEGY_COUNT = ServiceConstant.SERVICE_NAME + "_rule_code_strategy_count_";
}
