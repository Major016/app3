package cn.caijiajia.themis.application.utils;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import javax.servlet.http.HttpServletRequest;

@Slf4j
@RunWith(MockitoJUnitRunner.class)
class AddressUtilsTest {

    @Test
    public void getIpAddr() {
        String ip = "127.0.0.1";
        String ips = "127.0.0.1,192.168.1.1";
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);

        Mockito.when(request.getHeader("X-Real-IP")).thenReturn(ip);
        assert ip.equals(AddressUtils.getIpAddr(request));

        Mockito.when(request.getHeader("X-Real-IP")).thenReturn("unknown");
        Mockito.when(request.getHeader("X-Forwarded-For")).thenReturn(ip);
        assert ip.equals(AddressUtils.getIpAddr(request));

        Mockito.when(request.getHeader("X-Real-IP")).thenReturn("unknown");
        Mockito.when(request.getHeader("X-Forwarded-For")).thenReturn(ips);
        assert ip.equals(AddressUtils.getIpAddr(request));

        Mockito.when(request.getHeader("X-Real-IP")).thenReturn("");
        Mockito.when(request.getHeader("X-Forwarded-For")).thenReturn("unknown");
        Mockito.when(request.getHeader("Proxy-Client-IP")).thenReturn(ip);
        assert ip.equals(AddressUtils.getIpAddr(request));

        Mockito.when(request.getHeader("X-Real-IP")).thenReturn("unknown");
        Mockito.when(request.getHeader("X-Forwarded-For")).thenReturn(null);
        Mockito.when(request.getHeader("Proxy-Client-IP")).thenReturn("unknown");
        Mockito.when(request.getHeader("WL-Proxy-Client-IP")).thenReturn(ip);
        assert ip.equals(AddressUtils.getIpAddr(request));

        Mockito.when(request.getHeader("X-Real-IP")).thenReturn("unknown");
        Mockito.when(request.getHeader("X-Forwarded-For")).thenReturn("");
        Mockito.when(request.getHeader("Proxy-Client-IP")).thenReturn("unknown");
        Mockito.when(request.getHeader("WL-Proxy-Client-IP")).thenReturn(null);
        Mockito.when(request.getHeader("HTTP_CLIENT_IP")).thenReturn(ip);
        assert ip.equals(AddressUtils.getIpAddr(request));

        Mockito.when(request.getHeader("X-Real-IP")).thenReturn("unknown");
        Mockito.when(request.getHeader("X-Forwarded-For")).thenReturn("unknown");
        Mockito.when(request.getHeader("Proxy-Client-IP")).thenReturn("unknown");
        Mockito.when(request.getHeader("WL-Proxy-Client-IP")).thenReturn("unknown");
        Mockito.when(request.getHeader("HTTP_CLIENT_IP")).thenReturn("unknown");
        Mockito.when(request.getHeader("HTTP_X_FORWARDED_FOR")).thenReturn(ip);
        assert ip.equals(AddressUtils.getIpAddr(request));

        Mockito.when(request.getHeader("X-Real-IP")).thenReturn("unknown");
        Mockito.when(request.getHeader("X-Forwarded-For")).thenReturn("unknown");
        Mockito.when(request.getHeader("Proxy-Client-IP")).thenReturn("unknown");
        Mockito.when(request.getHeader("WL-Proxy-Client-IP")).thenReturn("unknown");
        Mockito.when(request.getHeader("HTTP_CLIENT_IP")).thenReturn("unknown");
        Mockito.when(request.getHeader("HTTP_X_FORWARDED_FOR")).thenReturn("unknown");
        Mockito.when(request.getRemoteAddr()).thenReturn(ip);
        assert ip.equals(AddressUtils.getIpAddr(request));
    }

}