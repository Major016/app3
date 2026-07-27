package cn.caijiajia.aresplus.consumer;

import cn.caijiajia.aresplus.application.service.TenantGenerateOssService;
import cn.caijiajia.aresplus.application.service.TenantGenerateUidService;
import cn.caijiajia.aresplus.dto.req.TenantMqOssReq;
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
 * The type Tenant generate oss consumer.
 */
@Component
@Slf4j
public class TenantGenerateOssConsumer implements MessageListener {

    @Autowired
    private TenantGenerateOssService tenantGenerateOssService;
    /**
     * 处理接收到的消息
     *
     * @param message 接收到的消息实例
     */
    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("message:{}", messageBody);
        if (StringUtils.isBlank(messageBody)) {
            return;
        }
        try{
            TenantMqOssReq data = JSONObject.parseObject(messageBody, TenantMqOssReq.class);
            tenantGenerateOssService.saveOss(data);
        }catch (Exception e){
            log.error("TenantGenerateOssConsumer:{}",messageBody,e);
        }

    }
}
