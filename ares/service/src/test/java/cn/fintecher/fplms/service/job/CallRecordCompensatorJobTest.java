package cn.fintecher.fplms.service.job;

import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.JobResultReporter;
import cn.caijiajia.schedulerplus.client.JobZkClient;
import cn.fintecher.fplms.entity.domain.PlcCallRecord;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.repository.PlcCallRecordReposittory;
import cn.fintecher.fplms.service.service.PlcCallRecordServer;
import com.querydsl.core.types.Predicate;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.Arrays;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class CallRecordCompensatorJobTest {
    @Mock
    PlcCallRecordReposittory plcCallRecordReposittory;
    @Mock
    PlcCallRecordServer plcCallRecordServer;
    @Mock
    RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @Mock
    Configs configs;
    @Mock
    JobZkClient jobZkClient;
    @Mock
    JobResultReporter jobResultReporter;
    @InjectMocks
    CallRecordCompensatorJob callRecordCompensatorJob;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecute() throws Exception {
        PlcCallRecord plcCallRecord = Mockito.mock(PlcCallRecord.class);
        when(plcCallRecordReposittory.plcCallRecords(anyLong(), anyInt(), anyInt())).thenReturn(Arrays.<PlcCallRecord>asList(plcCallRecord));
        when(plcCallRecordReposittory.findOne(any(Predicate.class))).thenReturn(null);
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);
        when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(configs.getCallRecordCompensateNumber()).thenReturn(Integer.valueOf(0));
        when(configs.getCallRecordCompensateRedisExpire()).thenReturn(Integer.valueOf(0));
        when(configs.getCallUuidRecordDay()).thenReturn(Integer.valueOf(0));
        when(configs.getCallUuidRecordDay()).thenReturn(Integer.valueOf(0));

        JobResult result = callRecordCompensatorJob.execute("externalData");
    }

}