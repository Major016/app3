package cn.fintecher.fplms.service.job;

import cn.caijiajia.schedulerplus.client.DispatchForm;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.JobResultReporter;
import cn.caijiajia.schedulerplus.client.JobZkClient;
import cn.fintecher.fplms.service.repository.CaseActionRepository;
import cn.fintecher.fplms.service.repository.CaseFollowupRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;

import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.when;

/**
 * @author
 */
public class CaseActionJobTest {
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    CaseFollowupRecordRepository caseFollowupRecordRepository;
    @Mock
    CaseActionRepository caseActionRepository;
    @Mock
    JobZkClient jobZkClient;
    @Mock
    JobResultReporter jobResultReporter;
    @InjectMocks
    CaseActionJob caseActionJob;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecute() throws Exception {
        when(caseFollowupRecordRepository.findCaseNumber(anyString(), anyString())).thenReturn(Arrays.<String>asList("findCaseNumberResponse"));
        when(caseActionRepository.isExists(anyString())).thenReturn(0);

        JobResult result = caseActionJob.execute("externalData");
    }

    @Test
    public void testExecute2() throws Exception {
        JobResult result = caseActionJob.execute("jobScheduleId", "externalData");
    }

    @Test
    public void testExecuteJob() throws Exception {
        caseActionJob.executeJob(new DispatchForm());
    }

}