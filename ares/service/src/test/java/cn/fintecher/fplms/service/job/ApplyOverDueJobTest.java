package cn.fintecher.fplms.service.job;

import cn.caijiajia.schedulerplus.client.DispatchForm;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.JobResultReporter;
import cn.caijiajia.schedulerplus.client.JobZkClient;
import cn.fintecher.fplms.service.repository.CaseApplyRecordRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;

import static org.mockito.Mockito.when;

/**
 * @author
 */
@RunWith(MockitoJUnitRunner.class)
public class ApplyOverDueJobTest {
    @Mock
    CaseApplyRecordRepository caseApplyRecordRepository;
    @Mock
    JobZkClient jobZkClient;
    @Mock
    JobResultReporter jobResultReporter;
    @InjectMocks
    ApplyOverDueJob applyOverDueJob;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecute() throws Exception {
        when(caseApplyRecordRepository.queryOverdueApplyNo()).thenReturn(Arrays.<String>asList("queryOverdueApplyNoResponse"));

        JobResult result = applyOverDueJob.execute("externalData");
    }

    @Test
    public void testExecute2() throws Exception {
        JobResult result = applyOverDueJob.execute("jobScheduleId", "externalData");
    }

    @Test
    public void testExecuteJob() throws Exception {
        applyOverDueJob.executeJob(new DispatchForm());
    }

}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme