package cn.caijiajia.aresplus.application.utils;

import cn.caijiajia.framework.exceptions.HttpClientException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.SocketTimeoutException;
import java.util.concurrent.Callable;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@SpringBootTest
public class RetryUtilsTest {

    @Mock
    private Callable<?> callable;

    @Test
    public void retryCallWhenFeignTimeOut() throws Exception {
        // when
        when(callable.call()).thenThrow(new HttpClientException("HttpClientException", new SocketTimeoutException("SocketTimeoutException")));
        // act
        RetryUtils.retryCallWhenFeignTimeOut(callable, 3);
    }

}