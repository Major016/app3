package cn.fintecher.fplms.service.producer;

import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.fintecher.fplms.service.job.sendmessage.MessageMqEntity;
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
public class MqProducerTest {
    @Mock
    CjjRabbitTemplate rabbitTemplate;
    @Mock
    CjjRabbitTemplate asyncRabbitTemplate;
    @InjectMocks
    MqProducer mqProducer;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testSendLoginMessage() throws Exception {
        mqProducer.sendLoginMessage(new MessageMqEntity());
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme