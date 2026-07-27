package cn.caijiajia.collection.delegator;

import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.framework.exceptions.HttpClientException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.Callable;

@Slf4j
@Component
public class FeignClientDelegator {

    protected static Configs configs;

    @Autowired
    public void setConfigs(Configs configs) {
        FeignClientDelegator.configs = configs;
    }

    /**
     * 通用代理
     *
     * @param closure 方法体
     * @param developerMessage 追踪用日志说明
     * @param connectTimeout connectTimeout
     * @param readTimeout readTimeout
     */
    public static <V> V doDelegate(Callable<V> closure, String developerMessage, Object connectTimeout, Object readTimeout) {
        // 设置超时时间
        HttpClientThreadLocal.setConnectTimeout(getRealTimeOut(connectTimeout));
        HttpClientThreadLocal.setReadTimeout(getRealTimeOut(readTimeout));

        try {
            return closure.call();
        } catch (HttpClientException e) {
            log.error("{}HttpClient请求异常:{}", developerMessage, e.getMessage());
        } catch (Exception e) {
            log.error("{}Http调用异常:{}", developerMessage, e.getMessage());
        }
        return null;
    }

    /**
     * 获得timeOut时间
     *
     * @param timeOut 获得timeOut
     */
    private static Integer getRealTimeOut(Object timeOut) {
        if (timeOut == null) {
            return null;
        }
        if (timeOut instanceof String) {
            return configs.getHttpTimeOutThreshold().get(timeOut);
        } else if (timeOut instanceof Integer) {
            return (Integer) timeOut;
        } else {
            log.error("入参类型错误,timeOut:{}",timeOut);
            return null;
        }
    }
}
