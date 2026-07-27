package cn.fintecher.fplms.service.utils;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.global.ErrorResponse;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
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
     * dealFeignClientExceptionLog
     *
     * @param e       e
     * @param message message
     * @param param   param
     */
    public static void dealFeignClientExceptionLog(Exception e, String message, Object... param) {
        if (e == null) {
            log.error(message, param);
            return;
        }
        if (e.getCause() instanceof SocketTimeoutException) {
            log.warn(message, param, e);
            return;
        }
        if (e.getCause() instanceof CjjClientException) {
            log.warn(message, param, e);
            return;
        }
        if (e instanceof HttpClientException) {
            HttpClientException httpClientException = (HttpClientException) e;
            Integer httpStatusCode = httpClientException.getHttpStatusCode();
            if (httpStatusCode != null && httpStatusCode == HttpStatus.SC_UNPROCESSABLE_ENTITY) {
                log.warn(message, param, e);
                return;
            }
        }
        log.error(message, param, e);
    }

    /**
     * dealSentinelException
     *
     * @param e e
     */
    public static void dealSentinelException(Exception e) {
        if (e instanceof HttpClientException) {
            HttpClientException httpClientException = (HttpClientException) e;
            // 异常码
            Integer httpStatusCode = httpClientException.getHttpStatusCode();
            // 熔断
            if (ErrorResponseConstant.SENTINEL_CODE.equals(httpStatusCode)) {
                throw new CjjClientException(httpClientException.getHttpStatusCode(), httpClientException.getMessage());
            }
            // 异常响应
            ErrorResponse errorResponse = httpClientException.getErrorResponse();
            // 熔断
            if (errorResponse != null && ErrorResponseConstant.SENTINEL_CODE.equals(errorResponse.getCode())) {
                throw new CjjClientException(errorResponse.getCode(), errorResponse.getMessage());
            }
        }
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
        if (e instanceof HttpClientException) {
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
        if (e.getCause() instanceof HttpClientException) {
            HttpClientException httpClientException = (HttpClientException) e.getCause();
            Integer httpStatusCode = httpClientException.getHttpStatusCode();
            if (httpStatusCode != null && httpStatusCode == HttpStatus.SC_UNPROCESSABLE_ENTITY) {
                String message = httpClientException.getMessage();
                if (StringUtils.isBlank(message)) {
                    return message;
                }
                return tryGetJsonMessage(message);
            }
        }
        String message = e.getMessage();
        if (StringUtils.isNotBlank(message)) {
            return tryGetJsonMessage(message);
        }
        if(Objects.nonNull(e.getCause())){
            String causeMessage = e.getCause().getMessage();
            if (StringUtils.isNotBlank(causeMessage)) {
                return tryGetJsonMessage(causeMessage);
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
