package cn.caijiajia.aresplus.consumer;

import cn.caijiajia.aresplus.application.service.caseinfo.CaseScreenAssistService;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.aresplus.domain.bo.CaseScreenAssistInitMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.Charset;

/**
 * 同屏辅助初始化消息消息
 *
 * @author shijianpeng
 */
@Component
@Slf4j
public class CaseScreenAssistInitConsumer implements MessageListener {

    @Resource
    private CaseScreenAssistService caseScreenAssistService;

    @Override
    public void onMessage(Message message) {
        // 消息体
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("message:{}", messageBody);
        if (StringUtils.isBlank(messageBody)) {
            // 消息体为空
            return;
        }
        // 解析
        CaseScreenAssistInitMsg caseScreenAssistInitMsg = JsonUtil.readValue(messageBody, CaseScreenAssistInitMsg.class);
        if (caseScreenAssistInitMsg == null) {
            // 解析失败
            log.error("message body parse error,message:{}", messageBody);
            return;
        }
        // 处理数据
        try {
            caseScreenAssistService.callbackScreenAssistRecord(caseScreenAssistInitMsg);
        } catch (Exception e) {
            log.error("deal screen assist msg error", e);
        }
    }
}
