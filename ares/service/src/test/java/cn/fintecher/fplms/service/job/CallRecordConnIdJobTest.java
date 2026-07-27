package cn.fintecher.fplms.service.job;

import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.JobResultReporter;
import cn.caijiajia.schedulerplus.client.JobZkClient;
import cn.fintecher.fplms.common.model.request.YiXunCallRecordReq;
import cn.fintecher.fplms.common.model.response.YiXunCallRecordResp;
import cn.fintecher.fplms.common.vo.YiXunCallRecordVo;
import cn.fintecher.fplms.entity.domain.PlcCallRecord;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.feign.YiXunFeignClient;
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
public class CallRecordConnIdJobTest {
    @Mock
    PlcCallRecordReposittory plcCallRecordReposittory;
    @Mock
    PlcCallRecordServer plcCallRecordServer;
    @Mock
    YiXunFeignClient yiXunFeignClient;
    @Mock
    Configs configs;
    @Mock
    RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @Mock
    JobZkClient jobZkClient;
    @Mock
    JobResultReporter jobResultReporter;
    @InjectMocks
    CallRecordConnIdJob callRecordConnIdJob;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecute() throws Exception {
        PlcCallRecord plcCallRecord = Mockito.mock(PlcCallRecord.class);
        when(plcCallRecordReposittory.plcConnRecords(anyLong(), anyInt(), anyInt())).thenReturn(Arrays.<PlcCallRecord>asList(plcCallRecord));
        when(plcCallRecordReposittory.plcConnRecords()).thenReturn(Arrays.<String>asList("plcConnRecordsResponse"));
        when(plcCallRecordReposittory.findOne(any(Predicate.class))).thenReturn(null);
        when(yiXunFeignClient.listYiXunCallRecords(any(YiXunCallRecordReq.class))).thenReturn(new YiXunCallRecordResp("status", "errorMessage", Arrays.<YiXunCallRecordVo>asList(new YiXunCallRecordVo())));
        when(configs.getExecuteV2Switch()).thenReturn(Integer.valueOf(0));
        when(configs.getCallRecordInfoNumber()).thenReturn(Integer.valueOf(0));
        when(configs.getCallRecordCompensateRedisExpire()).thenReturn(Integer.valueOf(0));
        when(configs.getCallUuidRecordDay()).thenReturn(Integer.valueOf(0));
        when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(null);
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);
        when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);

        JobResult result = callRecordConnIdJob.execute("externalData");
    }

}