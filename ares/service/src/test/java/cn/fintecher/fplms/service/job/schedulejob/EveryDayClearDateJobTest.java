package cn.fintecher.fplms.service.job.schedulejob;

import cn.caijiajia.schedulerplus.client.DispatchForm;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.fintecher.fplms.service.job.caseinit.EverDayResourceClear;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.verify;

/**
 * @author
 */
public class EveryDayClearDateJobTest {
    @Mock
    EverDayResourceClear everDayResourceClear;
    @InjectMocks
    EveryDayClearDateJob everyDayClearDateJob;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecute() throws Exception {
        JobResult result = everyDayClearDateJob.execute("externalData");
        verify(everDayResourceClear).initTodayMoney();
        Assert.assertNotNull(result);
    }

    @Test
    public void testExecuteJob() throws Exception {
        everyDayClearDateJob.executeJob(new DispatchForm());
    }

}

