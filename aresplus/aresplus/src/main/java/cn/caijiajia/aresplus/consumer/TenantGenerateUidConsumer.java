package cn.caijiajia.aresplus.consumer;

import cn.caijiajia.aresplus.application.service.TenantGenerateUidService;
import cn.caijiajia.aresplus.dto.req.TenantMqUidReq;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;

/**
 * 租户生成UID消费者类，实现MessageListener接口
 * 该类作为消息的监听者，用于处理与租户生成UID相关的消息
 */
@Component
@Slf4j
public class TenantGenerateUidConsumer implements MessageListener {

    @Autowired
    private TenantGenerateUidService tenantGenerateUidService;
    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("message:{}", messageBody);
        if (StringUtils.isBlank(messageBody)) {
            return;
        }
        try{
            TenantMqUidReq data = JSONObject.parseObject(messageBody, TenantMqUidReq.class);
            tenantGenerateUidService.generateUid(data);
        }catch (Exception e){
            log.error("TenantGenerateUid:{}",messageBody,e);
        }

    }
}
