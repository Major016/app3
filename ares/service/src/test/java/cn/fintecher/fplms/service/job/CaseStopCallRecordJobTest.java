package cn.fintecher.fplms.service.job;

import cn.caijiajia.schedulerplus.client.DispatchForm;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.JobResultReporter;
import cn.caijiajia.schedulerplus.client.JobZkClient;
import cn.fintecher.fplms.service.utils.SFTPUtils;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

/**
 * @author
 */
public class CaseStopCallRecordJobTest {
    @Mock
    SFTPUtils sFTPUtils;
    @Mock
    JobZkClient jobZkClient;
    @Mock
    JobResultReporter jobResultReporter;
    @InjectMocks
    CaseStopCallRecordJob caseStopCallRecordJob;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecute() throws Exception {
        JobResult result = caseStopCallRecordJob.execute("");
    }

    @Test
    public void testExecute2() throws Exception {
        JobResult result = caseStopCallRecordJob.execute("jobScheduleId", "");
    }

    @Test
    public void testExecuteJob() throws Exception {
        caseStopCallRecordJob.executeJob(new DispatchForm());
    }


}