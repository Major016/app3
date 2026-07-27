package cn.caijiajia.collectionchannel.application.util;

import cn.caijiajia.collectionchannel.dto.resp.BaseResp;
import cn.caijiajia.collectionchannel.infrastructure.constant.BaseConstants;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.global.ErrorResponse;
import cn.caijiajia.mvc.exceptions.CjjClientException;

import java.net.SocketTimeoutException;

/**
 * ExceptionUtil
 *
 * @author shijianpeng
 */
public class ExceptionUtil {

    /**
     * dealTimeOutException
     *
     * @param e e
     */
    public static void dealTimeOutException(Exception e) {
        if (e == null) {
            return;
        }
        if (e.getCause() == null) {
            return;
        }
        if (e.getCause() instanceof SocketTimeoutException) {
            throw new CjjClientException(BaseResp.ResponseCode.TIME_OUT_ERROR.getCode(), BaseResp.ResponseCode.TIME_OUT_ERROR.getMsg());
        }
        // 处理熔断异常
        dealSentinelException(e);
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
            if (BaseConstants.SENTINEL_CODE.equals(httpStatusCode)) {
                throw new CjjClientException(httpClientException.getHttpStatusCode(), httpClientException.getMessage());
            }
            // 异常响应
            ErrorResponse errorResponse = httpClientException.getErrorResponse();
            // 熔断
            if (errorResponse != null && BaseConstants.SENTINEL_CODE.equals(errorResponse.getCode())) {
                throw new CjjClientException(errorResponse.getCode(), errorResponse.getMessage());
            }
        }
    }

}
