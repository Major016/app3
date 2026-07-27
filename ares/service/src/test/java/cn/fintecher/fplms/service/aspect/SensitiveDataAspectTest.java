package cn.fintecher.fplms.service.aspect;

import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class SensitiveDataAspectTest {
    @Mock
    private Configs configs;
    @Mock
    private SwitchConfigs switchConfigs;
    @Mock
    private ProceedingJoinPoint proceedingJoinPoint;
    @Mock
    private HttpServletRequest httpServletRequest;

    @InjectMocks
    private SensitiveDataAspect sensitiveDataAspect;

    @Test
    public void testDoSensitiveWhenObjectIsNullThenReturnNull() throws Throwable {
        when(proceedingJoinPoint.proceed()).thenReturn(null);
        Object result = sensitiveDataAspect.doSensitive(proceedingJoinPoint);
        Assert.assertNull(result);
    }

    @Test
    public void testDoSensitiveWhenAresSensitiveSwitchIsZeroThenReturnObject() throws Throwable {
        when(switchConfigs.getAresSensitiveSwitch()).thenReturn(1);
        String str = "15154744774";
        when(proceedingJoinPoint.proceed()).thenReturn(str);

        ServletRequestAttributes servletRequestAttributes = new ServletRequestAttributes(httpServletRequest);
        RequestContextHolder.setRequestAttributes(servletRequestAttributes);

        Object result = sensitiveDataAspect.doSensitive(proceedingJoinPoint);
        Assert.assertEquals(str, result);
    }

    @Test
    public void testException() throws Throwable {
        when(switchConfigs.getAresSensitiveSwitch()).thenReturn(1);
        String str = "15154744774";
        when(proceedingJoinPoint.proceed()).thenReturn(str);

        Object result = sensitiveDataAspect.doSensitive(proceedingJoinPoint);
        Assert.assertEquals(str, result);
    }

}