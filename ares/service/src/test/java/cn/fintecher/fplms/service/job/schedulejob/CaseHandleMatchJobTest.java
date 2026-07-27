package cn.fintecher.fplms.service.job.schedulejob;

import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.schedulerplus.client.DispatchForm;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.JobResultReporter;
import cn.caijiajia.schedulerplus.client.JobZkClient;
import cn.fintecher.fplms.service.job.batchday.CaseHandleJob;
import cn.fintecher.fplms.service.repository.BatchJobStatusRepository;
import cn.fintecher.fplms.service.repository.RuleCodeRepository;
import com.querydsl.core.types.Predicate;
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
public class CaseHandleMatchJobTest {

    @Mock
    CaseHandleJob caseHandleJob;
    @Mock
    DistributedLock distributedLock;
    @Mock
    BatchJobStatusRepository batchJobStatusRepository;
    @Mock
    RuleCodeRepository ruleCodeRepository;
    @Mock
    JobZkClient jobZkClient;
    @Mock
    JobResultReporter jobResultReporter;
    @InjectMocks
    CaseHandleMatchJob caseHandleMatchJob;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecute() throws Exception {
        when(caseHandleJob.judgejobSwitch(anyInt())).thenReturn(true);
        when(caseHandleJob.jobIsDone()).thenReturn(true);
        when(caseHandleJob.isExecuteBase()).thenReturn(true);
        when(caseHandleJob.executeBaseDistribute(any(List.class))).thenReturn(0);
        when(batchJobStatusRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(ruleCodeRepository.findAll(any(Predicate.class))).thenReturn(null);

        JobResult result = caseHandleMatchJob.execute("externalData");
        Assert.assertNotNull(result);
        verify(caseHandleJob).runImportResource(anyInt(), anyInt());
    }

    @Test
    public void testExecute3() throws Exception {
        JobResult result = caseHandleMatchJob.execute("jobScheduleId", "externalData");
        Assert.assertNotNull(result);
    }

    @Test
    public void testExecuteJob() throws Exception {
        caseHandleMatchJob.executeJob(new DispatchForm());
    }

}
