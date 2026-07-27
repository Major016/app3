package cn.caijiajia.textengine.chat.graph.engine.record;

import cn.caijiajia.textengine.chat.graph.dao.mapper.ChatFlowMessageMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowMessage;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.verify;

/**
 * 流程消息记录服务单元测试。
 *
 * @author AI
 * @date 2026-05-09
 */
public class FlowMessageRecordServiceTest {

    /** 流程消息 Mapper Mock */
    private ChatFlowMessageMapper chatFlowMessageMapper;

    /** 被测流程消息记录服务 */
    private FlowMessageRecordService service;

    /**
     * 初始化消息 Mapper Mock。
     */
    @Before
    public void setUp() {
        chatFlowMessageMapper = Mockito.mock(ChatFlowMessageMapper.class);
        service = new FlowMessageRecordService();
        ReflectionTestUtils.setField(service, "flowMessageMapper", chatFlowMessageMapper);
    }

    /**
     * 验证用户消息会写入用户来源和文本消息类型。
     */
    @Test
    public void recordUserMessageShouldInsertUserMessage() {
        service.recordUserMessage("FI001", "S001", "U001", "你好");

        FlowMessage message = captureInsertedMessage();
        assertEquals("S001", message.getSessionId());
        assertEquals("U001", message.getUid());
        assertEquals("你好", message.getContent());
        assertEquals("USER", message.getSource());
        assertEquals("TEXT", message.getMessageType());
        assertEquals("FI001", message.getFlowSerial());
        assertNotNull(message.getMessageId());
        assertNotNull(message.getCreatedAt());
        assertNotNull(message.getUpdatedAt());
    }

    /**
     * 验证机器人回复会写入机器人来源并关联节点实例。
     */
    @Test
    public void recordBotMessageShouldInsertBotMessage() {
        service.recordBotMessage("FI001", "S001", "NI001", "您好");

        FlowMessage message = captureInsertedMessage();
        assertEquals("S001", message.getSessionId());
        assertEquals("您好", message.getContent());
        assertEquals("BOT", message.getSource());
        assertEquals("TEXT", message.getMessageType());
        assertEquals("FI001", message.getFlowSerial());
        assertEquals("NI001", message.getRefMessageId());
    }

    private FlowMessage captureInsertedMessage() {
        ArgumentCaptor<FlowMessage> captor = ArgumentCaptor.forClass(FlowMessage.class);
        verify(chatFlowMessageMapper).save(captor.capture());
        return captor.getValue();
    }
}
