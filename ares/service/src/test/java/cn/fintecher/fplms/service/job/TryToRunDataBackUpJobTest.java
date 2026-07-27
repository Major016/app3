package cn.fintecher.fplms.service.job;

import cn.caijiajia.schedulerplus.client.DispatchForm;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.JobResultReporter;
import cn.caijiajia.schedulerplus.client.JobZkClient;
import cn.fintecher.fplms.service.service.HandleStockCaseInfoService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.verify;

/**
 * @author
 */
public class TryToRunDataBackUpJobTest {

    @Mock
    HandleStockCaseInfoService handleStockCaseInfoService;
    @Mock
    JobZkClient jobZkClient;
    @Mock
    JobResultReporter jobResultReporter;
    @InjectMocks
    TryToRunDataBackUpJob tryToRunDataBackUpJob;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecute() throws Exception {
        JobResult result = tryToRunDataBackUpJob.execute("externalData");
        verify(handleStockCaseInfoService).truncateHandleStockInfo();
        verify(handleStockCaseInfoService).insertHandleStockInfo();
    }

    @Test
    public void testExecute2() throws Exception {
        JobResult result = tryToRunDataBackUpJob.execute("jobScheduleId", "externalData");
    }

    @Test
    public void testExecuteJob() throws Exception {
        tryToRunDataBackUpJob.executeJob(new DispatchForm());
    }

}