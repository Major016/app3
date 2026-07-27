package cn.fintecher.fplms.service.job;

import cn.caijiajia.schedulerplus.client.DispatchForm;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.JobResultReporter;
import cn.caijiajia.schedulerplus.client.JobZkClient;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.slf4j.Logger;

import static org.mockito.Mockito.when;

/**
 * @author
 */
public class ForecastSurplusQueryJobTest {
    @Mock
    ForecastDistributeScheduled forecastDistributeScheduled;
    @Mock
    Logger logger;
    @Mock
    JobZkClient jobZkClient;
    @Mock
    JobResultReporter jobResultReporter;
    @InjectMocks
    ForecastSurplusQueryJob forecastSurplusQueryJob;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecute() throws Exception {
        when(forecastDistributeScheduled.surplusQuery()).thenReturn(0);

        JobResult result = forecastSurplusQueryJob.execute("externalData");
    }

    @Test
    public void testExecute2() throws Exception {
        JobResult result = forecastSurplusQueryJob.execute("jobScheduleId", "externalData");
    }

    @Test
    public void testExecuteJob() throws Exception {
        forecastSurplusQueryJob.executeJob(new DispatchForm());
    }


}