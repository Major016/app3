package cn.caijiajia.aresplus.consumer.negotiate;

import cn.caijiajia.aresplus.application.service.negotiate.NegotiateRepaymentService;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.Charset;

/**
 * 协商还款-审批结果
 *
 * @author shijianpeng
 */
@Component
@Slf4j
public class NegotiateRepaymentApprovalResultConsumer implements MessageListener {
    @Resource
    private NegotiateRepaymentService negotiateRepaymentService;

    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("message:{}", messageBody);
        ApprovalResultResp resp = JsonUtil.readValue(messageBody, new TypeReference<ApprovalResultResp>() {
        });
        if (resp == null) {
            log.error("read json error:{}", messageBody);
            return;
        }
        try {
            negotiateRepaymentService.tryAfterApproval(resp);
        } catch (CjjClientException e) {
            log.warn("warn,resp:{}", resp, e);
        } catch (Exception e) {
            log.error("error,resp:{}", resp, e);
        }
    }

}
