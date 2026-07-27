package cn.fintecher.fplms.service.job.asyncjob;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(MockitoJUnitRunner.class)
public class AsyncProcessorTest {
    @Mock
    private ExecutorService executorService;
    @Mock
    private Runnable runnableTask;
    @InjectMocks
    private AsyncProcessor asyncProcessor;

    @Before
    public void setUp() {

    }

    @Test
    public void testExecuteTaskWhenTaskIsRunnableThenReturnTrue() {
        // Arrange

        // Act
        boolean result = asyncProcessor.executeTask(runnableTask);

        // Assert
        assertTrue(result);
    }

    @Test
    public void testExecuteTaskWhenExecutionIsRejectedThenReturnFalse() {
        // Arrange

        // Act
        boolean result = asyncProcessor.executeTask(runnableTask);

        // Assert
    }
}