package cn.caijiajia.collectioncore.listener;

import cn.caijiajia.collectioncore.domain.bo.ReplyNluMqMsg;
import cn.caijiajia.collectioncore.service.aisms.AiSmsActionService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 交互式短信客户回复延迟nlu消息 see cn.caijiajia.collectioncore.service.aisms.AiSmsActionService#sendRepayNluMq(java.lang.String)
 * @author liuxiang2640
 * @date 2024/4/24
 */
@Component
@Slf4j
public class AiSmsReplyDelayNluListener  {

    @Resource
    private AiSmsActionService aiSmsActionService;

    /**
     * 交互式短信客户回复延迟nlu消息
     * @param repayNluMqMsg 延迟消息
     */
    public void aiSmsReplyDelayNlu(@Payload ReplyNluMqMsg repayNluMqMsg) {
        log.info("AiSmsReplyDelayNluListener messageBody:{}", JSON.toJSONString(repayNluMqMsg));
        try{
            aiSmsActionService.handReplyDelayNlu(repayNluMqMsg);
        } catch (Exception e){
            log.warn(" aiSmsActionService.handRepayDelayNlu Exception",e);
        }
    }
}
