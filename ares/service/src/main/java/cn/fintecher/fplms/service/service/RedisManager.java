package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.service.constant.RedisKeyConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * redis获取
 *
 * @ClassName RedisManager
 * @Author liuyafei
 * @Date 2025 /7/8 14:03
 * @Version 1.0
 */
@Slf4j
@Service
public class RedisManager {

    @Autowired
    private RedisTemplate<String,Object> jacksonObjectRedisTemplate;


    /**
     * Get value from redis object.
     *
     * @param key the key
     * @return the object
     */
    public Object getValueFromRedis(String key){
        return jacksonObjectRedisTemplate.opsForValue().get(key);
    }

    /**
     * Sets to redis.
     *
     * @param redisKey   the redis key
     * @param redisValue the redis value
     * @param timeout    the timeout
     * @param unit       the unit
     */
    public void setToRedis(String redisKey, String redisValue, long timeout, TimeUnit unit) {
        try {
            jacksonObjectRedisTemplate.opsForValue().set(redisKey, redisValue, timeout, unit);
        } catch(Exception e) {
            log.error("redis set error", e);
        }
    }

    /**
     * Set if absent boolean.
     *
     * @param key     the key
     * @param value   the value
     * @param timeout the timeout
     * @param unit    the unit
     * @return the boolean
     */
    public Boolean setIfAbsent(String key,String value,long timeout,TimeUnit unit){
        return  jacksonObjectRedisTemplate.opsForValue().setIfAbsent(key, value, timeout, unit);
    }

    /**
     * Increment.
     *
     * @param key   the key
     * @param value the value
     * @param num   the num
     */
    public void increment(String key, String value,int num){
        jacksonObjectRedisTemplate.opsForHash().increment(key, value, num);
    }

    /**
     * Get expire long.
     *
     * @param key the key
     * @return the long
     */
    public Long getExpire(String key){
        return jacksonObjectRedisTemplate.getExpire(key);

    }

    /**
     * Expire at.
     *
     * @param key      the key
     * @param expireAt the expire at
     */
    public void expireAt(String key, Date expireAt){
        jacksonObjectRedisTemplate.expireAt(key, expireAt);
    }





}
