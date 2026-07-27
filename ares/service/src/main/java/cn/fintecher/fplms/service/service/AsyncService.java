package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.utils.UuidUtil;
import cn.fintecher.fplms.service.constant.RedisKeyConstant;
import cn.fintecher.fplms.service.model.response.AsyncDataResponse;
import lombok.extern.slf4j.Slf4j;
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
    public <V> CommonResult<AsyncDataResponse> asyncCall(ThreadPoolTaskExecutor threadPoolTaskExecutor, Callable<V> callable) {
        // 请求序列号
        String requestSerial = UuidUtil.get32UUID();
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
            jacksonObjectRedisTemplate.opsForValue().set(RedisKeyConstant.API_RESULT_KEY + requestSerial, v,
                    1, TimeUnit.MINUTES);
        });
        // 返回
        AsyncDataResponse asyncDataResponse = new AsyncDataResponse();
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
        String redisKey = RedisKeyConstant.API_RESULT_KEY + requestSerial;
        Object resp = jacksonObjectRedisTemplate.opsForValue().get(redisKey);
        if (resp instanceof CommonResult) {
            return (CommonResult<V>) resp;
        }
        // 数据未到位
        if (resp == null) {
            return CommonResultUtil.fail(ErrorResponseConstant.ASYNC_DATA_NOT_READY_CODE, ErrorResponseConstant.ASYNC_DATA_NOT_READY_MSG);
        }
        // 异常
        if (resp instanceof CjjException) {
            throw ((CjjException) resp);
        }
        // api异常
        if (resp instanceof HttpClientException) {
            throw ((HttpClientException) resp);
        }
        // 未知异常
        if (resp instanceof Exception) {
            log.error("Unknown exception occurred", (Exception) resp);
            throw new CjjServerException();
        } else {
            log.error("Unknown exception occurred,resp:{}", resp);
            throw new CjjServerException();
        }
    }
}
