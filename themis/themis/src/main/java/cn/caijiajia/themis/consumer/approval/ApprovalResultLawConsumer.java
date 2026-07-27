package cn.caijiajia.themis.consumer.approval;

import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.themis.application.utils.JsonUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.Charset;

/**
 * 法诉委案审批结果消息
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class ApprovalResultLawConsumer implements MessageListener {

    @Resource
    private ApprovalResultHandlerFactory approvalResultHandlerFactory;

    @Override
    public void onMessage(Message message) {
        // 消息体
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("message:{}", messageBody);
        // 解析消息体
        ApprovalResultResp resp = JsonUtil.readValue(messageBody, new TypeReference<ApprovalResultResp>() {
        });
        // 判断消息体是否为空
        if (resp == null) {
            log.error("read json error:{}", messageBody);
            return;
        }
        try {
            // 调用处理
            approvalResultHandlerFactory.getInstance(resp.getApplyCategory()).handle(resp);
        } catch (Exception e) {
            log.error("error,resp:{}", resp, e);
        }
    }
}
