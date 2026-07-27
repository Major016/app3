package cn.fintecher.fplms.service.producer;

import cn.caijiajia.collectionbase.common.ExchangeConstants;
import cn.caijiajia.collectionbase.req.JobExecReq;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * JobExecProducer
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class JobExecProducer {
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    /**
     * 发送aresJob执行Job消息
     *
     * @param req req
     */
    public void sendMsg(JobExecReq req) {
        log.info("start,jobExecMsg:{}", req);
        rabbitTemplate.convertAndSend(ExchangeConstants.ARESJOB_EXECUTE_JOB_EXCHANGE, null, req);
        log.info("end");
    }
}
