package cn.fintecher.fplms.service.producer;

import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.fintecher.fplms.common.bo.CaseStopMsg;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

/**
 * @author
 */
@RunWith(MockitoJUnitRunner.class)
public class CaseStopProducerTest {

    @Mock
    CjjRabbitTemplate rabbitTemplate;
    @InjectMocks
    CaseStopProducer caseStopProducer;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testSendMsg() throws Exception {
        caseStopProducer.sendMsg(new CaseStopMsg("caseNumber"));
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme