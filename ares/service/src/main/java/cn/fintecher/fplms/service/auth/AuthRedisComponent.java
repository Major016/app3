package cn.fintecher.fplms.service.auth;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * The type Auth redis component.
 */
@Slf4j
@Component
public class AuthRedisComponent {

    @Autowired
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;

    /**
     * 保存数据进redis，过期时间为当天
     *
     * @param key   the key
     * @param value the value
     */
    public void setDataToRedis(String key, String value) {
        DateTime dateTime = DateUtil.endOfDay(new Date());
        long expiredTime = DateUtil.between(new Date(), dateTime, DateUnit.SECOND);
        log.info("data-redis,key:{},value:{}", key, value);
        jacksonObjectRedisTemplate.opsForValue().set(key, value, expiredTime, TimeUnit.SECONDS);
    }

    /**
     * 保存数据进redis，过期时间为当天
     *
     * @param key   the key
     * @param value the value
     */
    public void setDataToRedis(String key, Map<String, Object> value) {
        DateTime dateTime = DateUtil.endOfDay(new Date());
        long expiredTime = DateUtil.between(new Date(), dateTime, DateUnit.SECOND);
        log.info("case-redis,key:{},value:{}", key, value);
        jacksonObjectRedisTemplate.opsForValue().set(key, value, expiredTime, TimeUnit.SECONDS);
    }

    /**
     * Gets data by redis.
     *
     * @param key the key
     * @return the data by redis
     */
    public String getDataByRedis(String key) {
        return JSON.toJSONString(jacksonObjectRedisTemplate.opsForValue().get(key));
    }

    /**
     * Gets data like by redis.
     *
     * @param key the key
     * @return the data like by redis
     */
    public String getDataLikeByRedis(String key) {
        return JSON.toJSONString(jacksonObjectRedisTemplate.keys(key));
    }

    /**
     * Gets data time by redis.
     *
     * @param key the key
     * @return the data time by redis
     */
    public Long getDataTimeByRedis(String key) {
        return jacksonObjectRedisTemplate.getExpire(key, TimeUnit.SECONDS);
    }

    /**
     * Delete key.
     *
     * @param key the key
     */
    public void deleteKey(String key) {
        log.info("删除key:{}", key);
        jacksonObjectRedisTemplate.delete(key);
    }

    /**
     * Has key boolean.
     *
     * @param key the key
     * @return the boolean
     */
    public Boolean hasKey(String key) {
        return jacksonObjectRedisTemplate.hasKey(key);
    }

    /**
     * Gets value.
     *
     * @param key the key
     * @return the value
     */
    public String getValue(String key) {
        return (String) jacksonObjectRedisTemplate.opsForValue().get(key);
    }

    /**
     * Gets obj value.
     *
     * @param key the key
     * @return the obj value
     */
    public Object getObjValue(String key) {
        return jacksonObjectRedisTemplate.opsForValue().get(key);
    }
}
