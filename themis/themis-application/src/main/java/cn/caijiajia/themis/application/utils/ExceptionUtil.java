package cn.caijiajia.themis.application.utils;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import com.github.rholder.retry.RetryException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;

import java.net.SocketTimeoutException;

/**
 * ExceptionUtil
 *
 * @author shijianpeng
 */
@Slf4j
public class ExceptionUtil {

    /**
     * dealTimeOutException
     *
     * @param e e
     */
    public static void dealTimeOutException(Exception e) {
        // 超时
        if (e != null && e.getCause() instanceof SocketTimeoutException) {
            log.warn("timeout", e);
            return;
        }
        // 客户端异常
        if (e != null && e.getCause() instanceof CjjClientException) {
            log.warn("cjj client error", e);
            return;
        }
        log.error("error", e);
    }

    /**
     * dealFeignClientException
     *
     * @param e       e
     * @param message message
     * @param params  params
     */
    public static void dealFeignClientException(Exception e, String message, Object... params) {
        // 空
        if (e == null) {
            log.error(message, params);
            return;
        }
        // 超时
        if (e.getCause() instanceof SocketTimeoutException) {
            log.warn(message, params, e);
            return;
        }
        // 客户端异常
        if (e.getCause() instanceof CjjClientException) {
            log.warn(message, params, e);
            return;
        }
        // httpClientException
        if (e instanceof HttpClientException) {
            HttpClientException httpClientException = (HttpClientException) e;
            Integer httpStatusCode = httpClientException.getHttpStatusCode();
            if (httpStatusCode != null && httpStatusCode == HttpStatus.SC_UNPROCESSABLE_ENTITY) {
                log.warn(message, params, e);
                return;
            }
        }
        log.error(message, params, e);
    }

    /**
     * getMessage
     *
     * @param e e
     * @return String
     */
    public static String getMessageFromException(Exception e) {
        if (e == null) {
            return null;
        }
        if (e instanceof CjjException) {
            return e.getMessage();
        }
        // httpClient
        if (e instanceof HttpClientException) {
            if (e.getCause() instanceof CjjException) {
                CjjException cjjException = (CjjException) e.getCause();
                return tryGetJsonMessage(cjjException.getMessage());
            }
            // socket超时
            if (e.getCause() instanceof SocketTimeoutException) {
                return "系统超时";
            }
            // httpClientException
            HttpClientException httpClientException = (HttpClientException) e;
            Integer httpStatusCode = httpClientException.getHttpStatusCode();
            if (httpStatusCode != null && httpStatusCode == HttpStatus.SC_UNPROCESSABLE_ENTITY) {
                String message = httpClientException.getMessage();
                if (StringUtils.isBlank(message)) {
                    return message;
                }
                return tryGetJsonMessage(message);
            }
        }
        // 重试异常
        if (e instanceof RetryException) {
            if (e.getCause() instanceof CjjException) {
                CjjException cjjException = (CjjException) e.getCause();
                return tryGetJsonMessage(cjjException.getMessage());
            }
        }
        // 空
        String message = e.getMessage();
        if (StringUtils.isNotBlank(message)) {
            return tryGetJsonMessage(message);
        }
        return null;
    }

    /**
     * 尝试解析json
     *
     * @param message message
     * @return String
     */
    private static String tryGetJsonMessage(String message) {
        JSONObject jsonObject;
        try {
            jsonObject = JSONObject.parseObject(message);
        } catch (Exception ex) {
            return message;
        }
        return jsonObject.getString("message");
    }

}
