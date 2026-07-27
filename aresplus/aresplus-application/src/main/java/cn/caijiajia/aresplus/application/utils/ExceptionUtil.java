package cn.caijiajia.aresplus.application.utils;

import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;

import java.net.SocketTimeoutException;
import java.util.Objects;

/**
 * ExceptionUtil
 *
 * @author shijianpeng
 */
@Slf4j
public class ExceptionUtil {

    /**
     * dealFeignClientException
     *
     * @param e e
     */
    public static void dealFeignClientExceptionWithThrow(Exception e) {
        if (e != null && e.getCause() instanceof SocketTimeoutException) {
            log.warn("timeout", e);
            return;
        }
        if (e != null && e.getCause() instanceof CjjClientException) {
            log.warn("cjj client error", e);
            throw (CjjClientException) e.getCause();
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
        if (e == null) {
            log.error(message, params);
            return;
        }
        if (e.getCause() instanceof SocketTimeoutException) {
            log.warn(message, params, e);
            return;
        }
        if (e.getCause() instanceof CjjClientException) {
            log.warn(message, params, e);
            return;
        }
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
        // cjj 异常
        String message1 = e.getMessage();
        if (e instanceof CjjException) {
            return message1;
        }
        // socket超时
        if (e instanceof SocketTimeoutException) {
            return ErrorResponseConstant.REQUEST_API_TIMEOUT_MSG;
        }
        if (e instanceof HttpClientException) {
            // socket超时
            if (e.getCause() instanceof SocketTimeoutException) {
                return ErrorResponseConstant.REQUEST_API_TIMEOUT_MSG;
            }
            // 其他422异常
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
        // 被包装的HttpClientException
        if (e.getCause() instanceof HttpClientException) {
            HttpClientException httpClientException = (HttpClientException) e.getCause();
            Integer httpStatusCode = httpClientException.getHttpStatusCode();
            // 422 异常
            if (httpStatusCode != null && httpStatusCode == HttpStatus.SC_UNPROCESSABLE_ENTITY) {
                String message = httpClientException.getMessage();
                if (StringUtils.isBlank(message)) {
                    return message;
                }
                return tryGetJsonMessage(message);
            }
        }
        if(StringUtils.isNotBlank(message1)){
            return tryGetJsonMessage(message1);
        }
        if(Objects.nonNull(e.getCause())){
            String message = e.getCause().getMessage();
            if (StringUtils.isNotBlank(message)) {
                return tryGetJsonMessage(message);
            }
        }
        return null;
    }

    /**
     * getMessage
     *
     * @param e e
     * @return String
     */
    public static String getMessageFromHttpClientException(Exception e) {
        if (e instanceof HttpClientException) {
            if (e.getCause() instanceof CjjException) {
                CjjException cjjException = (CjjException) e.getCause();
                return tryGetJsonMessage(cjjException.getMessage());
            }
            if (e.getCause() instanceof SocketTimeoutException) {
                return ErrorResponseConstant.REQUEST_API_TIMEOUT_MSG;
            }
            String message = e.getMessage();
            if (StringUtils.isNotBlank(message)) {
                return tryGetJsonMessage(message);
            }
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