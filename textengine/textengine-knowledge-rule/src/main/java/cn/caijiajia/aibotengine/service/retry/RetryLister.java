package cn.caijiajia.aibotengine.service.retry;

import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.RetryCallback;
import org.springframework.retry.RetryContext;
import org.springframework.retry.listener.RetryListenerSupport;
import org.springframework.stereotype.Component;

/**
 * 重试监听器
 * @author liuxiang2640
 * @date 2024/7/22
 * description: 重试监听器
 */
@Component
@Slf4j
public class RetryLister extends RetryListenerSupport {
    @Override
    public <T, E extends Throwable> void close(RetryContext context, RetryCallback<T, E> callback, Throwable throwable) {
        log.info("重试监听器，重试机制结束===");
    }

    @Override
    public <T, E extends Throwable> void onError(RetryContext context, RetryCallback<T, E> callback, Throwable throwable) {
        log.info("重试监听器，监听到调用失败===");
    }

    @Override
    public <T, E extends Throwable> boolean open(RetryContext context, RetryCallback<T, E> callback) {
        log.info("重试监听器，重试机制开启===");
        return true;
    }
}
