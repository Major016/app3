package cn.fintecher.fplms.service.job.schedulejob;

import cn.caijiajia.schedulerplus.client.DispatchForm;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.JobResultReporter;
import cn.caijiajia.schedulerplus.client.JobZkClient;
import cn.fintecher.fplms.service.job.caseinit.CasePtpStatusCheck;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.slf4j.Logger;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class CasePtpStatusCheckJobTest {
    @Mock
    CasePtpStatusCheck casePtpStatusCheck;
    @Mock
    Logger logger;
    @Mock
    JobZkClient jobZkClient;
    @Mock
    JobResultReporter jobResultReporter;
    @InjectMocks
    CasePtpStatusCheckJob casePtpStatusCheckJob;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecute() throws Exception {
        JobResult result = casePtpStatusCheckJob.execute("externalData");
        verify(casePtpStatusCheck).bpStatusCheck();
        Assert.assertNotNull(result);
    }

    @Test
    public void testExecute2() throws Exception {
        JobResult result = casePtpStatusCheckJob.execute("jobScheduleId", "externalData");
        Assert.assertNotNull(result);
    }

    @Test
    public void testExecuteJob() throws Exception {
        casePtpStatusCheckJob.executeJob(new DispatchForm());
    }

}

