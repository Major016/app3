package cn.fintecher.fplms.service.job;

import cn.caijiajia.schedulerplus.client.DispatchForm;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.JobResultReporter;
import cn.caijiajia.schedulerplus.client.JobZkClient;
import cn.fintecher.fplms.service.job.context.CustTagesContext;
import cn.fintecher.fplms.service.service.CustTagsService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.slf4j.Logger;

import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class SyncCustTagsJobTest {
    @Mock
    CustTagsService custTagsService;
    @Mock
    Logger logger;
    @Mock
    JobZkClient jobZkClient;
    @Mock
    JobResultReporter jobResultReporter;
    @InjectMocks
    SyncCustTagsJob syncCustTagsJob;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecute() throws Exception {
        JobResult result = syncCustTagsJob.execute("externalData");
    }

    @Test
    public void testGenerateBatchNo() throws Exception {
        String result = SyncCustTagsJob.generateBatchNo(new GregorianCalendar(2024, Calendar.DECEMBER, 27, 16, 47).getTime());
    }

    @Test
    public void testExecute3() throws Exception {
        JobResult result = syncCustTagsJob.execute("jobScheduleId", "externalData");
    }

    @Test
    public void testExecuteJob() throws Exception {
        syncCustTagsJob.executeJob(new DispatchForm());
    }

}