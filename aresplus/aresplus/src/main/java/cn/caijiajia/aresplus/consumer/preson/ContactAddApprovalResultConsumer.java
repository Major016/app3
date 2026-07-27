package cn.caijiajia.aresplus.consumer.preson;

import cn.caijiajia.aresplus.application.service.person.PersonContactService;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcContactAddApplyMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcContactAddApply;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.Charset;

/**
 * 新增联系人
 *
 * @author qiumingli
 */
@Component
@Slf4j
public class ContactAddApprovalResultConsumer implements MessageListener {
    @Resource
    private PersonContactService personContactService;
    @Resource
    private PlcContactAddApplyMapper plcContactAddApplyMapper;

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
            personContactService.processApprovalResults(null, new UserModel(), resp, null, null);
        } catch (CjjClientException e) {
            log.warn("warn,resp:{}", resp, e);
        } catch (Exception e) {
            log.error("error,resp:{}", resp, e);
        }
    }

}
