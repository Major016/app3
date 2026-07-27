package cn.caijiajia.collectioncore.listener;

import cn.caijiajia.collectioncore.domain.bo.AiSmsReplyMsg;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aisms.AiSmsRecord;
import cn.caijiajia.collectioncore.repository.aisms.AiSmsRecordRepository;
import cn.caijiajia.collectioncore.service.aisms.AiSmsActionService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 交互式短信客户回复消息
 *
 * @author liuxiang2640
 * @date 2024/4/24
 */
@Component
@Slf4j
public class AiSmsReplyListener {

    @Resource
    private AiSmsActionService aiSmsActionService;
    @Resource
    private AiSmsRecordRepository aiSmsRecordRepository;

    /**
     * 交互式短信客户回复消息
     *
     * @param aiSmsReplyMsg 回复消息
     */
    public void aiSmsReply(@Payload AiSmsReplyMsg aiSmsReplyMsg) {
        log.info("AiSmsReplyListener, 接受消息内容为：{}", JSONObject.toJSONString(aiSmsReplyMsg));
        if (StringUtils.isAnyBlank(aiSmsReplyMsg.getInboundId(),
                aiSmsReplyMsg.getMsgId()) || Objects.isNull(aiSmsReplyMsg.getDeliverAt())) {
            log.warn("通知中心短信回复mq消息缺失字段，请找通知中心排查");
            return;
        }
        //幂等校验
        AiSmsRecord existReceiveRecord = aiSmsRecordRepository.queryBySmsSerial(aiSmsReplyMsg.getInboundId());
        if (existReceiveRecord != null) {
            log.info("消息重复，无需处理；{}", JSON.toJSONString(existReceiveRecord));
            return;
        }
        aiSmsActionService.handReply(aiSmsReplyMsg);
    }


}
