package cn.caijiajia.aresplus.application.service;

import cn.caijiajia.aresplus.application.utils.IdGenerator;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.RedisCacheKey;
import cn.caijiajia.aresplus.dto.resp.AsyncDataResp;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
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
    @Resource
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;

    /**
     * 异步调用
     *
     * @param threadPoolTaskExecutor 线程池
     * @param callable               调用
     * @param <V>                    类型
     * @return V
     */
    public <V> CommonResult<AsyncDataResp> asyncCall(ThreadPoolTaskExecutor threadPoolTaskExecutor, Callable<CommonResult<V>> callable) {
        // 请求序列号
        String requestSerial = IdGenerator.randomUUID();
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
            jacksonObjectRedisTemplate.opsForValue().set(this.getRedisKey(requestSerial), json, 1, TimeUnit.MINUTES);
            log.debug("requestSerial:{},resp:{}", requestSerial, json);
        });
        // 返回
        AsyncDataResp asyncDataResponse = new AsyncDataResp();
        asyncDataResponse.setRequestSerial(requestSerial);
        return CommonResultUtil.success(asyncDataResponse);
    }

    /**
     * 获取异步结果
     *
     * @param requestSerial 请求流水号
     * @param <V>           类型
     * @return CommonResult<V>
     */
    public <V> CommonResult<V> getAsyncCallResult(String requestSerial) {
        // 获取结果
        String redisKey = this.getRedisKey(requestSerial);
        String resp = (String) jacksonObjectRedisTemplate.opsForValue().get(redisKey);
        // 数据未到位
        if (StringUtils.isBlank(resp)) {
            return CommonResultUtil.fail(ErrorResponseConstant.ASYNC_DATA_NOT_READY_CODE, ErrorResponseConstant.ASYNC_DATA_NOT_READY_MSG);
        }
        return JsonUtil.readValue(resp, CommonResult.class);
    }

    /**
     * 获取key
     *
     * @param requestSerial 请求流水号
     * @return String
     */
    private String getRedisKey(String requestSerial) {
        return RedisCacheKey.API_RESULT.getCode() + requestSerial;
    }

}
