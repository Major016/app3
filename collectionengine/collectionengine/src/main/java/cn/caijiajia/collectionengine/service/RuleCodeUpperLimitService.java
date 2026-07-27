package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.bo.CaseRuleCodeUpperLimitBo;
import cn.caijiajia.collectionengine.common.constant.RedisCacheKey;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectTodayRuleCodeDistributionUpperLimitDi;
import cn.caijiajia.collectionengine.mapper.datahub.AdsAppCollectTodayRuleCodeDistributionUpperLimitDiMapper;
import cn.caijiajia.collectionengine.util.DateUtils;
import cn.caijiajia.redis.client.IRedisClient;
import cn.sunline.common.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.redis.core.ConvertingCursor;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 规则码上限拦截
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class RuleCodeUpperLimitService {
    @Resource
    private AdsAppCollectTodayRuleCodeDistributionUpperLimitDiMapper adsAppCollectTodayRuleCodeDistributionUpperLimitDiMapper;
    @Resource(name = "stringObjectRedis")
    private IRedisClient<String, Object> stringObjectRedisClient;
    @Resource
    private cn.caijiajia.cache.api.CacheManager cjjCacheManager;

    /**
     * 加载规则码上限拦截缓存
     *
     * @param batchNo 批次号
     * @return Map<String, CaseRuleCodeUpperLimitBo>
     */
    public Map<String, CaseRuleCodeUpperLimitBo> getRuleCodeUpperLimitCache(String batchNo) {
        return (Map<String, CaseRuleCodeUpperLimitBo>) cjjCacheManager.get(RedisCacheKey.RULE_CODE_UPPER_LIMIT, batchNo, (key) -> getRuleCodeUpperLimit(batchNo));
    }

    /**
     * 加载规则码上限拦截缓存
     *
     * @param batchNo 批次号
     * @return Map<String, CaseRuleCodeUpperLimitBo>
     */
    public Map<String, CaseRuleCodeUpperLimitBo> getRuleCodeUpperLimit(String batchNo) {
        List<AdsAppCollectTodayRuleCodeDistributionUpperLimitDi> todayRuleCodeDistributionUpperLimitList = adsAppCollectTodayRuleCodeDistributionUpperLimitDiMapper.selectByBatchNo(batchNo);
        if (CollectionUtils.isEmpty(todayRuleCodeDistributionUpperLimitList)) {
            return new HashMap<>(0);
        }
        // 过滤条件
        Predicate<AdsAppCollectTodayRuleCodeDistributionUpperLimitDi> filterPredicate = item ->
                StringUtils.isNotBlank(item.getRuleCode())
                        && item.getUpperLimit() != null
                        && StringUtils.isNotBlank(item.getReplaceRuleCode());
        // key
        Function<AdsAppCollectTodayRuleCodeDistributionUpperLimitDi, String> keyMapper = AdsAppCollectTodayRuleCodeDistributionUpperLimitDi::getRuleCode;
        // value
        Function<AdsAppCollectTodayRuleCodeDistributionUpperLimitDi, CaseRuleCodeUpperLimitBo> valueMapper = item -> {
            CaseRuleCodeUpperLimitBo caseRuleCodeUpperLimitBo = new CaseRuleCodeUpperLimitBo();
            caseRuleCodeUpperLimitBo.setRuleCode(item.getRuleCode());
            caseRuleCodeUpperLimitBo.setUpperLimit(item.getUpperLimit());
            caseRuleCodeUpperLimitBo.setReplaceRuleCode(item.getReplaceRuleCode());
            return caseRuleCodeUpperLimitBo;
        };
        return todayRuleCodeDistributionUpperLimitList.stream()
                .filter(filterPredicate)
                .collect(Collectors.toMap(keyMapper, valueMapper, (k1, k2) -> k2));
    }

    /**
     * 累加计次
     *
     * @param ruleCode 规则码
     * @return Long
     */
    public Long incrementTodayRuleCodeStrategyCount(String ruleCode) {
        String key = RedisCacheKey.RULE_CODE_STRATEGY_COUNT + ruleCode;
        // ++1
        Long count = stringObjectRedisClient.getRedisOps().opsForValue().increment(key);
        // 设置有效期
        stringObjectRedisClient.getRedisOps().expireAt(key, DateUtils.getTimeAtEndOfDay(new Date()));
        return count;
    }

    /**
     * 计次减1
     *
     * @param ruleCode 规则码
     * @return Long
     */
    public Long decrementTodayRuleCodeStrategyCount(String ruleCode) {
        String key = RedisCacheKey.RULE_CODE_STRATEGY_COUNT + ruleCode;
        // --1
        return stringObjectRedisClient.getRedisOps().opsForValue().decrement(key);
    }

    /**
     * 清除计次
     */
    public void clearTodayRuleCodeStrategyCount() {
        try {
            String pattern = RedisCacheKey.RULE_CODE_STRATEGY_COUNT + "*";
            RedisOperations<String, Object> redisOps = stringObjectRedisClient.getRedisOps();
            ScanOptions options = ScanOptions.scanOptions().match(pattern).build();
            try (Cursor<String> cursor = redisOps.executeWithStickyConnection(redisConnection -> (Cursor<String>) new ConvertingCursor<>(redisConnection.scan(options), redisOps.getKeySerializer()::deserialize))) {
                cursor.forEachRemaining(item -> stringObjectRedisClient.delete(item));
            }
        } catch (Exception e) {
            log.error("delete ruleCode count cache", e);
        }
    }

}