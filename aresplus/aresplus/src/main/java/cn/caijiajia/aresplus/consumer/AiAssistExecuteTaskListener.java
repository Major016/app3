package cn.caijiajia.aresplus.consumer;

import cn.caijiajia.aresplus.application.service.aiassist.AiAssistOperateService;
import cn.caijiajia.aresplus.dto.enums.ReductionStatusEnum;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcReductionApplyMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcReductionApply;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;
import java.util.Objects;

/**
 * ai辅助执行
 */
@Component
@Slf4j
public class AiAssistExecuteTaskListener implements MessageListener {

    @Autowired
    private AiAssistOperateService aiAssistOperateService;

    @Override
    public void onMessage(Message message) {
        //{ "uid": "uid", "workOrderNo": "workOrderNo", "bizSerial":"bizSerial","status": "status",
        // "succOrderNos": [ "no1", "no2" ], "failOrderNos": [ "no1", "no2" ] }
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("aiassist 执行：{}", messageBody);
        JSONObject jsonObject = JSONObject.parseObject(messageBody);
        aiAssistOperateService.taskExecute(jsonObject.getLong("id"));

    }
}
