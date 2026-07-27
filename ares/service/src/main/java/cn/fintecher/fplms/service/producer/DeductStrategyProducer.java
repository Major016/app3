package cn.fintecher.fplms.service.producer;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.fintecher.fplms.common.bo.DeductStrategyMsg;
import cn.fintecher.fplms.service.config.Configs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 策略扣款消息生产者
 *
 * @author shijianpeng
 */
@Component
public class DeductStrategyProducer {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private EventProducer eventProducer;
    @Resource
    private Configs configs;

    /**
     * 发送策略扣款消息
     *
     * @param deductStrategyMsg deductStrategyMsg
     */
    public void sendMsg(DeductStrategyMsg deductStrategyMsg) {
        logger.info("start,deductStrategyMsg:{}", deductStrategyMsg);
        eventProducer.send(configs.getEventDeductStrategyCode(), (new Date()).getTime(), deductStrategyMsg.getUid(), deductStrategyMsg);
        logger.info("end");
    }
}
