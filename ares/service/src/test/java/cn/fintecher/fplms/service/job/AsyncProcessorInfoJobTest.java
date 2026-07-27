package cn.fintecher.fplms.service.job;

import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.JobResultReporter;
import cn.caijiajia.schedulerplus.client.JobZkClient;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.slf4j.Logger;

/**
 * @author
 */
public class AsyncProcessorInfoJobTest {
    @Mock
    Logger logger;
    @Mock
    JobZkClient jobZkClient;
    @Mock
    JobResultReporter jobResultReporter;
    @InjectMocks
    AsyncProcessorInfoJob asyncProcessorInfoJob;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecute() throws Exception {
        JobResult result = asyncProcessorInfoJob.execute("externalData");
    }
}

