package cn.caijiajia.collectioncore.consumer;

import cn.caijiajia.collectioncore.domain.bo.AiCallAudioCallbackBo;
import cn.caijiajia.collectioncore.domain.bo.AiCallReportCallbackBo;
import cn.caijiajia.collectioncore.domain.bo.CallRecordCallBackBo;
import cn.caijiajia.collectioncore.service.ConsumerMsgService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * AI陪练机器人消费者
 *
 * @author sukailiang
 * @date 2025-11-04
 */
@Slf4j
@Component
public class AiBotConsumer {

    @Autowired
    private ConsumerMsgService consumerMsgService;

    /**
     * 消费AI陪练机器人话务回调
     *
     * @param msg 消息
     */
    public void callCallback(@Payload Map<String, Object> msg) {
        log.info("AiBotConsumer.callCallback, 接受消息内容为：{}", JSONObject.toJSONString(msg));

        try {
            // 将消息转换为BO对象
            CallRecordCallBackBo callBackBo = JSON.parseObject(JSON.toJSONString(msg), CallRecordCallBackBo.class);

            // 调用Service处理
            consumerMsgService.processAiBotCallCallback(callBackBo);
        } catch (Exception e) {
            log.error("AiBotConsumer.callCallback处理失败", e);
        }
    }

    /**
     * 消费AI陪练机器人录音回调
     *
     * @param msg 录音消息
     */
    public void audioCallback(@Payload Map<String, Object> msg) {
        log.info("AiBotConsumer.audioCallback, 接受消息内容为：{}", JSONObject.toJSONString(msg));

        try {
            // 将消息转换为BO对象
            AiCallAudioCallbackBo audioCallbackBo = JSON.parseObject(JSON.toJSONString(msg), AiCallAudioCallbackBo.class);

            // 调用Service处理
            consumerMsgService.processAiBotAudioCallback(audioCallbackBo);
        } catch (Exception e) {
            log.error("AiBotConsumer.audioCallback处理失败", e);
        }
    }

    /**
     * 消费AI陪练机器人报告评分回调
     *
     * @param msg 评分消息
     */
    public void scoreCallback(@Payload Map<String, Object> msg) {
        log.info("AiBotConsumer.scoreCallback, 接受消息内容为：{}", JSONObject.toJSONString(msg));

        try {
            // 将消息转换为BO对象
            AiCallReportCallbackBo reportCallbackBo = JSON.parseObject(JSON.toJSONString(msg), AiCallReportCallbackBo.class);

            // 调用Service处理
            consumerMsgService.processAiBotScoreCallback(reportCallbackBo);
        } catch (Exception e) {
            log.error("AiBotConsumer.scoreCallback处理失败", e);
        }
    }
}
