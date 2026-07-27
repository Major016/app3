package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.entity.domain.PlcMobileOperationLog;
import cn.fintecher.fplms.service.repository.PlcMobileOperationLogRepository;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.nio.charset.Charset;


@Component
@Slf4j
public class WorkPhoneShutDownOrRestartResultListener implements MessageListener {

    @Autowired
    private PlcMobileOperationLogRepository plcMobileOperationLogRepository;

    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("监听到工作手机关机重启回调mq消息:{}", messageBody);
        JSONObject jsonObject = JSON.parseObject(messageBody, JSONObject.class);
        String bizId = jsonObject.getString("bizId");
        String status = jsonObject.getString("status");
        if (StringUtils.isBlank(bizId) || StringUtils.isBlank(status)) {
            log.info("工作手机关机重启回调mq消息bizId或结果为空，不做处理,mqId={}", message.getMessageProperties().getMessageId());
            return;
        }
        PlcMobileOperationLog plcMobileOperationLog=plcMobileOperationLogRepository.queryPlcMobileOperationLogByBizId(bizId);
        plcMobileOperationLogRepository.updateOperateStatusByApplyNo(status,plcMobileOperationLog.getApplyNo());
    }
}
