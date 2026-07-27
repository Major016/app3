package cn.fintecher.fplms.service.utils;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.servlet.http.HttpServletRequest;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class AddressUtilsTest {

    @Mock
    private HttpServletRequest request;

    @Test
    public void testGetIpAddrWhenXRealIpIsValidThenReturnXRealIp() {
        // Arrange
        String expectedIp = "192.168.1.1";
        when(request.getHeader("X-Real-IP")).thenReturn(expectedIp);

        // Act 123
        String actualIp = AddressUtils.getIpAddr(request);

        // Assert
        assertEquals(expectedIp, actualIp);
    }

    @Test
    public void testGetIpAddrWhenXRealIpIsUnknownAndXForwardedForIsValidThenReturnXForwardedFor() {
        // Arrange
        String expectedIp = "192.168.1.2";
        when(request.getHeader("X-Real-IP")).thenReturn("unknown");
        when(request.getHeader("X-Forwarded-For")).thenReturn(expectedIp);

        // Act 111
        String actualIp = AddressUtils.getIpAddr(request);

        // Assert
        assertEquals(expectedIp, actualIp);
    }

    @Test
    public void testGetIpAddrWhenAllHeadersAreUnknownOrNullThenReturnRemoteAddr() {
        // Arrange
        String expectedIp = "192.168.1.3";
        when(request.getHeader("X-Real-IP")).thenReturn("unknown");
        when(request.getHeader("X-Forwarded-For")).thenReturn("unknown");
        when(request.getHeader("Proxy-Client-IP")).thenReturn(null);
        when(request.getHeader("WL-Proxy-Client-IP")).thenReturn(null);
        when(request.getHeader("HTTP_CLIENT_IP")).thenReturn(null);
        when(request.getHeader("HTTP_X_FORWARDED_FOR")).thenReturn(null);
        when(request.getRemoteAddr()).thenReturn(expectedIp);

        // Act
        String actualIp = AddressUtils.getIpAddr(request);

        // Assert
        assertEquals(expectedIp, actualIp);
    }
}