package cn.fintecher.fplms.service.producer;

import cn.caijiajia.bizevent.bo.EventMessage;
import cn.caijiajia.bizevent.service.EventProducer;
import cn.fintecher.fplms.common.bo.DeductStrategyMsg;
import cn.fintecher.fplms.service.config.Configs;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.*;

/**
 * @author
 */

@RunWith(MockitoJUnitRunner.class)
public class DeductStrategyProducerTest {

    @Mock
    EventProducer eventProducer;
    @Mock
    Configs configs;
    @InjectMocks
    DeductStrategyProducer deductStrategyProducer;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testSendMsg() throws Exception {
        when(eventProducer.send(anyString(), anyLong(), anyString(), any(Object.class))).thenReturn(new EventMessage("eventSourceSys", "eventCode", "eventTrackId", "eventSubject", "eventSubjectId", Long.valueOf(1), null, null, Long.valueOf(1), Long.valueOf(1), Long.valueOf(1)));
        when(configs.getEventDeductStrategyCode()).thenReturn("getEventDeductStrategyCodeResponse");

        deductStrategyProducer.sendMsg(new DeductStrategyMsg("deductNo", "operatorUserName", "operatorTime", "uid", Integer.valueOf(0)));
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme