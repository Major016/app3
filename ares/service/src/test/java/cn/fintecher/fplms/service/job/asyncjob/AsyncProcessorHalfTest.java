package cn.fintecher.fplms.service.job.asyncjob;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.concurrent.RejectedExecutionException;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(MockitoJUnitRunner.class)
public class AsyncProcessorHalfTest {

    @Test
    public void testExecuteTaskWhenTaskExecutedThenReturnTrue() {
        // Arrange
        Runnable task = () -> {
        };

        // Act
        boolean result = AsyncProcessorHalf.executeTask(task);

        // Assert
        assertTrue(result);
        AsyncProcessorHalf.getExecuteInfo();
    }


}