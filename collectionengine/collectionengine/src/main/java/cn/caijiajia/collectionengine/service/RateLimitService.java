package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.jasmine.RateLimiterClient;
import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.WaitStrategies;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * @author xiongzixuan
 * @date 2021/6/1 1:48 PM
 */
@Service
@Slf4j
public class RateLimitService {

    @Autowired
    private Configs configs;

    @Autowired
    private RateLimiterClient rateLimiterClient;

    @Value("${case.decision.jasmine.key}")
    private String caseDecisionRateLimitKey;

    @Value("${runbizflow.ratelimit.key}")
    private String runbizflowRateLimitKey;

    /**
     * 令牌桶限流
     *
     * @param rateLimitRetryInterval 重试间隔时间(毫秒)
     */
    public void rateLimit(Integer rateLimitRetryInterval) {
        // 建立重试机制
        Retryer<Boolean> retry = RetryerBuilder.<Boolean>newBuilder()
                .retryIfException()
                .retryIfResult(isAcquire -> Objects.equals(isAcquire, Boolean.FALSE))
                .withWaitStrategy(WaitStrategies.fixedWait(rateLimitRetryInterval, TimeUnit.MILLISECONDS))
                .build();
        // 获取令牌桶中的令牌
        try {
            retry.call(() -> rateLimiterClient.acquire(caseDecisionRateLimitKey));
        } catch (RetryException | ExecutionException e) {
            log.warn("获取令牌桶中令牌异常", e);
        }
    }

    /**
     * runBizFlow令牌桶限流
     */
    public void runBizFlowRateLimit() {
        // 建立重试机制
        Retryer<Boolean> retry = RetryerBuilder.<Boolean>newBuilder()
                .retryIfException()
                .retryIfResult(isAcquire -> Objects.equals(isAcquire, Boolean.FALSE))
                .withWaitStrategy(WaitStrategies.fixedWait(configs.getRunBizFlowConfigBo().getRateLimitRetryInterval(), TimeUnit.MILLISECONDS))
                .build();
        // 获取令牌桶中的令牌
        try {
            retry.call(() -> rateLimiterClient.acquire(runbizflowRateLimitKey));
        } catch (RetryException | ExecutionException e) {
            log.warn("获取令牌桶中令牌异常,e:{}", e);
        }
    }
}
