package cn.caijiajia.textengine.chat.graph.engine.record;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.dao.mapper.ChatFlowMessageMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.UUID;

/**
 * 流程消息记录服务。
 * <p>
 * 同步写入 flow_message 表，确保会话历史一致性。
 *
 * @author AI
 * @date 2026-05-07
 */
@Service
public class FlowMessageRecordService {

    /** 流程消息 Mapper */
    @Autowired
    private ChatFlowMessageMapper chatFlowMessageMapper;

    /**
     * 记录用户消息。
     *
     * @param instanceId 实例ID
     * @param sessionId  会话ID
     * @param uid        用户ID
     * @param content    消息内容
     */
    public void recordUserMessage(String instanceId, String sessionId, String uid, String content) {
        FlowMessage message = buildBaseMessage(instanceId, sessionId, content, Constants.MESSAGE_SOURCE_USER);
        message.setUid(uid);
        chatFlowMessageMapper.save(message);
    }

    /**
     * 记录机器人回复消息。
     *
     * @param instanceId     实例ID
     * @param sessionId      会话ID
     * @param nodeInstanceId 节点实例ID
     * @param content        消息内容
     */
    public void recordBotMessage(String instanceId, String sessionId, String nodeInstanceId, String content) {
        FlowMessage message = buildBaseMessage(instanceId, sessionId, content, Constants.MESSAGE_SOURCE_BOT);
        message.setRefMessageId(nodeInstanceId);
        chatFlowMessageMapper.save(message);
    }

    /**
     * 构建消息基础字段。
     *
     * @param instanceId 流程实例ID
     * @param sessionId  会话ID
     * @param content    消息内容
     * @param source     消息来源
     * @return 流程消息对象
     */
    private FlowMessage buildBaseMessage(String instanceId, String sessionId, String content, String source) {
        Date now = new Date();
        return FlowMessage.builder()
                .tenantCode(Constants.DEFAULT_TENANT_CODE)
                .sessionId(sessionId)
                .messageId(generateMessageId())
                .source(source)
                .content(content)
                .messageType(Constants.MESSAGE_TYPE_TEXT)
                .flowSerial(instanceId)
                .createdBy(Constants.SYS_USER)
                .updatedBy(Constants.SYS_USER)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    /**
     * 生成消息 ID。
     *
     * @return 消息 ID
     */
    private String generateMessageId() {
        return Constants.MESSAGE_ID_PREFIX + System.currentTimeMillis() + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }
}
