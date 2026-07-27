package cn.fintecher.fplms.service.producer;

import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.fintecher.fplms.service.model.request.AuditRequest;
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
public class AuditCoreProducerTest {
    @Mock
    CjjRabbitTemplate rabbitTemplate;
    @InjectMocks
    AuditCoreProducer auditCoreProducer;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testSendAudit() throws Exception {
        auditCoreProducer.sendAudit(new AuditRequest());
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme