package cn.caijiajia.aresplus.application.service.retry;

import cn.caijiajia.aresplus.application.service.aop.HttpClientApiConfig;
import cn.caijiajia.aresplus.application.service.aop.HttpClientApiKey;
import cn.caijiajia.aresplus.application.utils.RetryUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.Callable;

/**
 * RetryService
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class RetryService {

    /**
     * retryCall
     *
     * @param callable callable
     * @param <V>      V
     * @return V
     */
    @HttpClientApiConfig(key = HttpClientApiKey.RETRY_HANDLER)
    public <V> V retryCallWhenFeignTimeOut(Callable<V> callable, int retryTimes)  {
        return RetryUtils.retryCallWhenFeignTimeOut(callable, retryTimes);
    }

}
