package cn.fintecher.fplms.service.job.asyncjob;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertTrue;

@RunWith(MockitoJUnitRunner.class)
public class AsyncProcessQueueTest {

    @Test
    public void testExecuteTaskWhenTaskExecutedThenReturnTrue() {
        // Arrange
        Runnable task = () -> {
        };

        // Act
        boolean result = AsyncProcessQueue.execute(task);


        // Assert
        assertTrue(result);
        AsyncProcessQueue.executeHalf(task);
    }


}