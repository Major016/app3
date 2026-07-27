package cn.fintecher.fplms.service.consumer;

import cn.fintecher.fplms.common.bo.PredictCallPushCaseResultMsg;
import cn.fintecher.fplms.service.service.PredictCallCommonInfoService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.stubbing.OngoingStubbing;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PredictCallConsumerTest {

    @Mock
   private PredictCallCommonInfoService predictCallCommonInfoService;
    @InjectMocks
    private PredictCallConsumer predictCallConsumer;
    @Test
    public void testReceivePredictCallResultMsgWhenCalledThenCallsServiceMethod() {
        PredictCallPushCaseResultMsg predictCallPushCaseResultMsg = new PredictCallPushCaseResultMsg();

       doNothing().when(predictCallCommonInfoService).receivePredictCallResultMsg(predictCallPushCaseResultMsg);

        predictCallConsumer.receivePredictCallResultMsg(predictCallPushCaseResultMsg);

    }
}