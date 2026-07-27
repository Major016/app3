package cn.caijiajia.themis.application.service;

import cn.caijiajia.redis.client.IRedisClient;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.domain.enums.RedisCacheConfig;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.dto.resp.AsyncDataResp;
import cn.caijiajia.themis.dto.resp.CommonResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

/**
 * AsyncService
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class AsyncService {
    @Resource(name = "stringStringRedis")
    private IRedisClient<String, String> stringStringRedisClient;

    /**
     * 异步调用
     *
     * @param threadPoolTaskExecutor 线程池
     * @param callable               调用
     * @param <V>                    类型
     * @return V
     */
    public <V> CommonResp<AsyncDataResp> asyncCall(ThreadPoolTaskExecutor threadPoolTaskExecutor, Callable<CommonResp<V>> callable) {
        // 请求序列号
        String requestSerial = UUID.randomUUID().toString();
        // 异步
        threadPoolTaskExecutor.submit(() -> {
            // 执行业务逻辑
            Object v;
            try {
                v = callable.call();
            } catch (Exception e) {
                v = e;
            }
            // 放入缓存
            String json = JsonUtil.writeValueAsString(v);
            stringStringRedisClient.getRedisOps().opsForValue().set(this.getRedisKey(requestSerial), json, 1, TimeUnit.MINUTES);
            log.debug("requestSerial:{},resp:{}", requestSerial, json);
        });
        // 返回
        AsyncDataResp asyncDataResponse = new AsyncDataResp();
        asyncDataResponse.setRequestSerial(requestSerial);
        return CommonResp.ok(asyncDataResponse);
    }

    /**
     * 获取异步结果
     *
     * @param requestSerial 请求流水号
     * @param <V>           类型
     * @return CommonResult<V>
     */
    public <V> CommonResp<V> getAsyncCallResult(String requestSerial) {
        // 获取结果
        String redisKey = this.getRedisKey(requestSerial);
        String resp = stringStringRedisClient.getRedisOps().opsForValue().get(redisKey);
        // 数据未到位CommonResp
        if (StringUtils.isBlank(resp)) {
            return CommonResp.error(ResponseCode.ASYNC_DATA_NOT_READY.getCode(), ResponseCode.ASYNC_DATA_NOT_READY.getMsg());
        }
        return JsonUtil.readValue(resp, CommonResp.class);
    }

    /**
     * 获取key
     *
     * @param requestSerial 请求流水号
     * @return String
     */
    private String getRedisKey(String requestSerial) {
        return RedisCacheConfig.API_RESULT.getCode() + requestSerial;
    }
}
