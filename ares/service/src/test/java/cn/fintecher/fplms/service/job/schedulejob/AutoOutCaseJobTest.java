package cn.fintecher.fplms.service.job.schedulejob;

import cn.caijiajia.schedulerplus.client.DispatchForm;
import cn.caijiajia.schedulerplus.client.JobResultReporter;
import cn.caijiajia.schedulerplus.client.JobZkClient;
import cn.fintecher.fplms.service.repository.BatchJobStatusRepository;
import cn.fintecher.fplms.service.repository.mt.BatchJobStatusChildRepository;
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
public class AutoOutCaseJobTest {
    @Mock
    BatchJobStatusRepository batchJobStatusRepository;
    @Mock
    BatchJobStatusChildRepository batchJobStatusChildRepository;
    @Mock
    AutoOutCaseHandler autoOutCaseHandler;
    @Mock
    Logger logger;
    @Mock
    JobZkClient jobZkClient;
    @Mock
    JobResultReporter jobResultReporter;
    @InjectMocks
    AutoOutCaseJob autoOutCaseJob;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecute() throws Exception {
        when(batchJobStatusRepository.findBatchJobStatus()).thenReturn("findBatchJobStatusResponse");
        when(batchJobStatusRepository.findStatusByCaseAllot(anyString(), anyString())).thenReturn("findStatusByCaseAllotResponse");
        when(batchJobStatusChildRepository.findStatus(anyString(), anyString(), anyString())).thenReturn("findStatusResponse");
        when(autoOutCaseHandler.judgejobSwitch(anyString(), anyInt())).thenReturn(true);

        autoOutCaseJob.execute("externalData");
    }

    @Test
    public void testExecuteJob() throws Exception {
        autoOutCaseJob.executeJob(new DispatchForm());
    }

}
