package cn.caijiajia.aresplus.consumer.negotiate;

import cn.caijiajia.aresplus.application.service.negotiate.NegotiateRepaymentService;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.Charset;
import java.util.Map;

/**
 * 协商还款-确认结果
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class NegotiateRepaymentConfirmResultConsumer implements MessageListener {
    @Resource
    private NegotiateRepaymentService negotiateRepaymentService;

    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("message:{}", messageBody);
        Map<String, String> hashMap = JsonUtil.readValue(messageBody, new TypeReference<Map<String, String>>() {
        });
        if (hashMap == null) {
            log.error("read json error:{}", messageBody);
            return;
        }
        String bizSerial = hashMap.get("bizSerial");
        String status = hashMap.get("status");
        String desc = hashMap.get("desc");
        try {
            negotiateRepaymentService.tryAfterNegotiateConfirm(bizSerial, status, desc);
        } catch (CjjClientException e) {
            log.warn("warn,message:{}", hashMap, e);
        } catch (Exception e) {
            log.error("error,message:{}", hashMap, e);
        }
    }

}
