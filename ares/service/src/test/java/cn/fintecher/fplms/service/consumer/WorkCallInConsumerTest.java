package cn.fintecher.fplms.service.consumer;

import cn.fintecher.fplms.service.service.node.slot.WorkCallInMsg;
import cn.fintecher.fplms.service.service.node.slot.WorkCallInSlot;
import com.yomahub.liteflow.core.FlowExecutor;
import com.yomahub.liteflow.entity.data.LiteflowResponse;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class WorkCallInConsumerTest {

    @Mock
    private FlowExecutor flowExecutor;

    @InjectMocks
    private WorkCallInConsumer workCallInConsumer;

    @Test
    public void testCallInWhenInvokedThenExecute2RespCalledWithCorrectParameters() {
        // Arrange
        WorkCallInMsg workCallInMsg = new WorkCallInMsg();
        LiteflowResponse<WorkCallInSlot> response = new LiteflowResponse<>();

        when(flowExecutor.execute2Resp("workCallInEntrance", workCallInMsg, WorkCallInSlot.class)).thenReturn(response);

        // Act
        workCallInConsumer.callIn(workCallInMsg);

        // Assert
        verify(flowExecutor, times(1)).execute2Resp("workCallInEntrance", workCallInMsg, WorkCallInSlot.class);
    }

}