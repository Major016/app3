package cn.caijiajia.aresplus.application.utils;

import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.global.ErrorResponse;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * @author shijianpeng
 */
class ExceptionUtilTest {

    @Test
    void testDealFeignClientExceptionWithThrow() {
        ExceptionUtil.dealFeignClientExceptionWithThrow(new Exception("message", new Throwable("message")));
    }

    @Test
    void testDealFeignClientException() {
        ExceptionUtil.dealFeignClientException(new Exception("message", new Throwable("message")), "message", "params");
    }

    @Test
    void testGetMessageFromException() {
        String result = ExceptionUtil.getMessageFromException(new Exception("{\"message\":\"error\"}", new Throwable("message")));
        Assertions.assertEquals("error", result);
    }

    @Test
    void testGetMessageFromExceptionHttpClientException() {
        String result = ExceptionUtil.getMessageFromException(new Exception("{\"message\":\"error\"}", new HttpClientException(422, new ErrorResponse())));
        Assertions.assertEquals(null, result);
    }

    @Test
    void testGetMessageFromHttpCjjException() {
        String result = ExceptionUtil.getMessageFromHttpClientException(new HttpClientException("{\"message\":\"error\"}", new CjjClientException()));
        Assertions.assertEquals("您的操作有误，重新试试吧", result);
    }

    @Test
    void testGetMessageFromHttpClientException() {
        String result = ExceptionUtil.getMessageFromHttpClientException(new HttpClientException("{\"message\":\"error\"}", new HttpClientException(422, new ErrorResponse())));
        Assertions.assertEquals("error", result);
    }

}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme