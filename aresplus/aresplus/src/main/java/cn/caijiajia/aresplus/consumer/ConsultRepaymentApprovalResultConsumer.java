package cn.caijiajia.aresplus.consumer;


import cn.caijiajia.aresplus.application.service.caseinfo.ConsultRepaymentService;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.nio.charset.Charset;

/**
 * 协商还款审批结果
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class ConsultRepaymentApprovalResultConsumer implements MessageListener {
    @Resource
    private ConsultRepaymentService consultRepaymentService;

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
        ApprovalResultResp approvalResultResp = JsonUtil.readValue(messageBody, ApprovalResultResp.class);
        if (approvalResultResp == null) {
            // 解析失败
            log.error("message body parse error,message:{}", messageBody);
            return;
        }
        // 处理数据
        consultRepaymentService.tryConsultRepaymentAfterApproval(approvalResultResp);
    }
}