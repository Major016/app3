package cn.caijiajia.textengine.core.manage;

import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.text.MessageFormat;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * redis工具
 *
 * @author yaosongbing
 **/
@Component
@Slf4j
public class RedisManage {


    @Resource(name = "textengine")
    private RedisClient redisClient;


    /**
     * 获取 RedisClient
     * @return RedisClient
     */
    public RedisClient getRedisClient(){
        return redisClient;
    }

    /**
     * 取得redis值，对异常进线捕捉处理
     *
     * @param key redis key
     * @return 值
     */
    public String getRedisOpsValue(String key) {
        String value;
        try {
            value = redisClient.getRedisOps().opsForValue().get(key);
        } catch (Exception e) {
            log.warn("【RD】查询redis数据发生异常，key = " + key, e);
            return null;
        }
        return value;
    }

    /**
     * 设置redis值，对异常进线捕捉处理
     *
     * @param key   redis key
     * @param value 值
     */
    public void setRedisOpsValue(String key, String value) {

        try {
            redisClient.getRedisOps().opsForValue().set(key, value);
        } catch (Exception e) {
            log.warn(MessageFormat.format("【RD】设置redis缓存数据发生异常，key = {0}, value = {1}", key, value), e);
        }
    }

    /**
     * 设置redis值及过期时间，对异常进线捕捉处理
     *
     * @param key     redis key
     * @param value   值
     * @param timeout 超时时间
     * @param unit    时间单位
     */
    public void setRedisOpsValue(String key, String value, final long timeout, final TimeUnit unit) {

        try {
            redisClient.getRedisOps().opsForValue().set(key, value, timeout, unit);
        } catch (Exception e) {
            log.warn(MessageFormat.format("【RD】设置redis缓存数据发生异常，key = {0}, value = {1}, timeout = {2}, timeUnit = {3}", key, value, timeout, unit), e);
        }
    }

    /**
     * 设置redis值及过期时间，对异常进线捕捉处理
     *
     * @param key     redis key
     * @param value   值
     * @param timeout 超时时间
     * @param unit    时间单位
     * @return {@link Boolean }
     */
    public Boolean setIfAbsent(String key, String value, final long timeout, final TimeUnit unit) {
        try {
            return redisClient.getRedisOps().opsForValue().setIfAbsent(key, value, timeout, unit);
        } catch (Exception e) {
            log.warn(MessageFormat.format("【RD】设置redis缓存数据发生异常，key = {0}, value = {1}, timeout = {2}, timeUnit = {3}", key, value, timeout, unit), e);
        }
        return false;
    }

    /**
     * 到期
     *
     * @param key     key
     * @param timeout 超时
     * @param unit    单位
     */
    public void expire(String key, long timeout, TimeUnit unit) {
        redisClient.getRedisOps().expire(key, timeout, unit);
    }


    /**
     * deleteRedisOpsValue
     * @param key redis key
     */
    public void deleteRedisOpsValue(String key) {
        try {
            redisClient.delete(key);
        } catch (Exception e) {
            log.warn(MessageFormat.format("【RD】清除redis缓存数据发生异常，key = {0}", key), e);
        }
    }


    /**
     * 存取缓存
     *
     * @param key           redisKey
     * @param valueSupplier 获取结果的方式
     * @param timeout       过去时间
     * @param unit          过期时间单位
     * @param isLoadCache   是否从缓存里面去
     * @return 结果对象
     */
    public JSONObject getSupplierCache(String key, Supplier<Object> valueSupplier, final long timeout, final TimeUnit unit, boolean isLoadCache) {
        //不走缓存，直接调用系统
        if (!isLoadCache) {
            Object value;
            try {
                value = valueSupplier.get();
            } catch (Exception e) {
                log.error("[RedisManage][getSupplierCache] key = {}", key, e);

                return null;
            }

            //没数据
            if (Objects.isNull(value)) {
                return null;
            }

            String valueJsonStr = JSONObject.toJSONString(value);
            return JSON.parseObject(valueJsonStr);
        }

        //走缓存
        String redisOpsValue = this.getRedisOpsValue(key);

        //没有缓存
        if (StringUtils.isBlank(redisOpsValue)) {
            Object value;
            try {
                value = valueSupplier.get();
            } catch (Exception e) {
                log.error("[RedisManage][getSupplierCache] key = {}", key, e);
                return null;
            }

            //没数据
            if (Objects.isNull(value)) {
                return null;
            }

            //有数据
            String valueJsonStr = JSONObject.toJSONString(value);

            //设置缓存
            this.setRedisOpsValue(key, valueJsonStr, timeout, unit);

            return JSON.parseObject(valueJsonStr);
        }

        //缓存数据
        return JSON.parseObject(redisOpsValue);
    }
}