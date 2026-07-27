package cn.caijiajia.collectioncore.listener;

import cn.caijiajia.collectioncore.common.req.PredictStopCallReq;
import cn.caijiajia.collectioncore.domain.enums.StopCallTypeEnum;
import cn.caijiajia.collectioncore.service.predictcall.PredictCallService;
import cn.caijiajia.collectioncore.service.predictcall.PredictCallStopService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Collections;

/**
 * 还款消息监听器
 * 目前仅用来处理预测外呼停催,后续有更多业务建议用调用链设计模式
 */
@Component(value = "repayResultListener")
@Slf4j
public class RepayResultListener implements MessageListener {

    @Autowired
    private PredictCallStopService predictCallStopService;

    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), StandardCharsets.UTF_8);
        JSONObject jsonObject = JSONObject.parseObject(messageBody, JSONObject.class);
        String messageId = jsonObject.getString("messageId");
        String status = jsonObject.getString("status");
        if (!"SUCCESS".equals(status)) {
            return;
        }
        String uid = jsonObject.getString("uid");
        if (StringUtils.isBlank(uid)) {
            log.error("还款消息异常,uid字段为空,messageId={}",messageId);
            return;
        }
        PredictStopCallReq req = new PredictStopCallReq();
        req.setUid(uid);
        req.setType(StopCallTypeEnum.STOP_BY_REPAY.name());
        predictCallStopService.stopCall(Collections.singletonList(req));
    }
}
