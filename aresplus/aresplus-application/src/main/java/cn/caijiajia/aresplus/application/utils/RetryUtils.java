package cn.caijiajia.aresplus.application.utils;

import cn.caijiajia.framework.exceptions.HttpClientException;
import lombok.extern.slf4j.Slf4j;

import java.net.SocketTimeoutException;
import java.util.concurrent.Callable;

/**
 * RetryUtils
 *
 * @author shijianpeng
 */
@Slf4j
public class RetryUtils {

    /**
     * retryCallWhenTimeOut
     *
     * @param callable   callable
     * @param retryTimes retryTimes
     * @param <V>        V
     * @return V
     */
    public static <V> V retryCallWhenFeignTimeOut(Callable<V> callable, int retryTimes) {
        for (int i = 0; i < retryTimes; i++) {
            try {
                log.info("retry call,times:{}", i + 1);
                V v = callable.call();
                log.info("retry,resp:{}", v);
                return v;
            } catch (HttpClientException e) {
                if (e.getCause() != null && e.getCause() instanceof SocketTimeoutException) {
                    log.warn("retry timeout", e);
                    continue;
                }
                throw e;
            } catch (Exception e) {
                log.error("retry error", e);
            }
        }
        return null;
    }

    /**
     * retryCallWhenTimeOut
     *
     * @param runnable   runnable
     * @param retryTimes retryTimes
     */
    public static void retryCallWhenException(Runnable runnable, int retryTimes) {
        for (int i = 0; i < retryTimes; i++) {
            try {
                log.info("retry call,times:{}", i + 1);
                runnable.run();
                break;
            } catch (Exception e) {
                log.error("retry error", e);
            }
        }
    }

}
