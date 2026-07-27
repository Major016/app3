package cn.fintecher.fplms.service.producer;

import cn.caijiajia.collectionbase.req.JobExecReq;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

/**
 * @author
 */
public class JobExecProducerTest {
    @Mock
    CjjRabbitTemplate rabbitTemplate;
    @InjectMocks
    JobExecProducer jobExecProducer;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testSendMsg() throws Exception {
        jobExecProducer.sendMsg(new JobExecReq());
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme