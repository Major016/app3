package cn.fintecher.fplms.service.job;

import cn.caijiajia.schedulerplus.client.DispatchForm;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.JobResultReporter;
import cn.caijiajia.schedulerplus.client.JobZkClient;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.BatchJobStatus;
import cn.fintecher.fplms.service.repository.BatchJobStatusRepository;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class CaseDistributeJobTest {
    @Mock
    List jodList;
    @Mock
    QueueDistributeScheduled queueDistributeScheduled;
    @Mock
    BatchJobStatusRepository batchJobStatusRepository;
    @Mock
    JobZkClient jobZkClient;
    @Mock
    JobResultReporter jobResultReporter;
    @InjectMocks
    CaseDistributeJob caseDistributeJob;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecute() throws Exception {
        when(jodList.size()).thenReturn(0);
        when(batchJobStatusRepository.findStatusByCaseAllot(anyString(), anyString())).thenReturn("findStatusByCaseAllotResponse");

        JobResult result = caseDistributeJob.execute("externalData");
    }

    @Test
    public void testGetJobStatus() throws Exception {
        BatchJobStatus result = caseDistributeJob.getJobStatus(Long.valueOf(1), "status", "batchNo", "jobType");
    }

    @Test
    public void testExecute2() throws Exception {
        JobResult result = caseDistributeJob.execute("jobScheduleId", "externalData");
    }

    @Test
    public void testExecuteJob() throws Exception {
        caseDistributeJob.executeJob(new DispatchForm());
    }

}