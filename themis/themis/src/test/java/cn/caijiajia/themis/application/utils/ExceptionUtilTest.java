package cn.caijiajia.themis.application.utils;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.net.SocketTimeoutException;

class ExceptionUtilTest {

    @Test
    void dealTimeOutException() {
        Exception exception = Mockito.mock(Exception.class);
        ExceptionUtil.dealTimeOutException(exception);

        SocketTimeoutException socketTimeoutException = Mockito.mock(SocketTimeoutException.class);
        ExceptionUtil.dealTimeOutException(socketTimeoutException);

        CjjClientException cjjClientException = Mockito.mock(CjjClientException.class);
        ExceptionUtil.dealTimeOutException(cjjClientException);
    }
}