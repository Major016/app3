package cn.fintecher.fplms.service.job;

import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.JobResultReporter;
import cn.caijiajia.schedulerplus.client.JobZkClient;
import cn.fintecher.fplms.entity.domain.PlcCallRecord;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.PlcCallRecordReposittory;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.service.CallRecordService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.Collections;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class CallRecordJobTest {
    @Mock
    PlcCallRecordReposittory plcCallRecordReposittory;
    @Mock
    Configs configs;
    @Mock
    RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    UserRepository userRepository;
    @Mock
    SwitchConfigs switchConfigs;
    @Mock
    CallRecordService callRecordService;
    @Mock
    JobZkClient jobZkClient;
    @Mock
    JobResultReporter jobResultReporter;
    @InjectMocks
    CallRecordJob callRecordJob;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecute() throws Exception {
        when(configs.getIvrHandleType()).thenReturn("getIvrHandleTypeResponse");
        when(configs.getCallRecordFileNumber()).thenReturn(Integer.valueOf(0));
        when(configs.getHistoryCallRecordDay()).thenReturn(Integer.valueOf(0));
        when(configs.getCallRecordCompensateRedisExpire()).thenReturn(Integer.valueOf(0));
        when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(null);
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);
        when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);
        PlcCallRecord plcCallRecord = Mockito.mock(PlcCallRecord.class);
        when(plcCallRecordReposittory.calluuids(any(), any(), any(), any())).thenReturn(Collections.singletonList(plcCallRecord));


        JobResult result = callRecordJob.execute("externalData");
    }

}