package cn.fintecher.fplms.service.utils;

import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.global.ErrorResponse;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.junit.Test;

/**
 * @author
 */
public class ExceptionUtilTest {

    @Test
    public void testDealFeignClientExceptionLog() throws Exception {
        ExceptionUtil.dealFeignClientExceptionLog(new HttpClientException(1010, new ErrorResponse(1010, 1010, "", "")),
                "", 1);
    }

    @Test(expected = CjjClientException.class)
    public void testDealSentinelException() throws Exception {
        ExceptionUtil.dealSentinelException(new HttpClientException(1010, new ErrorResponse(1010, 1010, "", "")));
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme