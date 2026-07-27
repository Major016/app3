package cn.fintecher.fplms.service.job.schedulejob;

import cn.caijiajia.schedulerplus.client.DispatchForm;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.JobResultReporter;
import cn.caijiajia.schedulerplus.client.JobZkClient;
import cn.fintecher.fplms.entity.domain.PlcCallRecord;
import cn.fintecher.fplms.entity.domain.PlcCallRecordSub;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.repository.PlcCallRecordReposittory;
import cn.fintecher.fplms.service.repository.PlcCallRecordSubRepository;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class CallRecordSubJobTest {
    @Mock
    PlcCallRecordReposittory plcCallRecordReposittory;
    @Mock
    PlcCallRecordSubRepository plcCallRecordSubRepository;
    @Mock
    Configs configs;
    @Mock
    JobZkClient jobZkClient;
    @Mock
    JobResultReporter jobResultReporter;
    @InjectMocks
    CallRecordSubJob callRecordSubJob;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecute() throws Exception {
        when(plcCallRecordReposittory.findByConnId(anyString())).thenReturn(new PlcCallRecord());
        when(plcCallRecordSubRepository.findByTime(anyString())).thenReturn(Arrays.<PlcCallRecordSub>asList(new PlcCallRecordSub()));
        when(configs.getAresCallRecordSubTime()).thenReturn(Integer.valueOf(0));

        JobResult result = callRecordSubJob.execute("externalData");
        Assert.assertNotNull(result);
    }

    @Test
    public void testExecuteJob() throws Exception {
        callRecordSubJob.executeJob(new DispatchForm());
    }

}

