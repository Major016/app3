package cn.fintecher.fplms.service.service;

import cn.caijiajia.collectionbase.req.JobExecReq;
import cn.caijiajia.collectionbase.req.JobExecStatusReq;
import cn.caijiajia.collectionbase.resp.JobExecStatusResp;
import cn.fintecher.fplms.service.producer.JobExecProducer;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class ManualDayBatchJobServiceTest {
    @Mock
    JobExecProducer jobExecProducer;
    @Mock
    RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @Mock
    ValueOperations<String, Object> mockValueOps;
    @InjectMocks
    ManualDayBatchJobService manualDayBatchJobService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecJob() throws Exception {
        manualDayBatchJobService.execJob(new JobExecReq());
        verify(jobExecProducer).sendMsg(any(JobExecReq.class));
    }

    @Test
    public void testGetJobExecuteStatus() throws Exception {
        when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(mockValueOps);

        JobExecStatusResp result = manualDayBatchJobService.getJobExecuteStatus(new JobExecStatusReq());
        Assert.assertEquals(null, result);
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme