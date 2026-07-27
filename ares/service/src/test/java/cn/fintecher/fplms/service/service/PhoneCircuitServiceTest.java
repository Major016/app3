package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.bo.CallRecordBo;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class PhoneCircuitServiceTest {
    @Mock
    StringRedisTemplate redisTemplate;
    @InjectMocks
    PhoneCircuitService phoneCircuitService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testCount() throws Exception {
        when(redisTemplate.expireAt(anyString(), any(Date.class))).thenReturn(Boolean.TRUE);
        when(redisTemplate.getExpire(anyString())).thenReturn(Long.valueOf(1));
        when(redisTemplate.opsForHash()).thenReturn(null);
        when(redisTemplate.opsForValue()).thenReturn(null);

        phoneCircuitService.count(new CallRecordBo("callId", "caseNumber", "callUUID", "connId", "callType", "ani", "dnis", "callResult", new GregorianCalendar(2024, Calendar.DECEMBER, 30, 17, 28).getTime(), new GregorianCalendar(2024, Calendar.DECEMBER, 30, 17, 28).getTime(), new GregorianCalendar(2024, Calendar.DECEMBER, 30, 17, 28).getTime(), "ringDuration", "callDuration", Long.valueOf(1), "userData", "phoneCircuitPrefix", "phone"));
    }
}