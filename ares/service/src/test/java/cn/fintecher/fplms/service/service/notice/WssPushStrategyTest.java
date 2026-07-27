package cn.fintecher.fplms.service.service.notice;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.WebSocketMessage;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.service.repository.MsgNoticePushRepository;
import cn.fintecher.fplms.service.repository.MsgNoticeRepository;
import cn.fintecher.fplms.service.service.WebSocketService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Date;
import java.util.Optional;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class WssPushStrategyTest {
    @Mock
    WebSocketService webSocketService;
    @Mock
    MsgNoticeRepository msgNoticeRepository;
    @Mock
    MsgNoticePushRepository msgNoticePushRepository;
    @InjectMocks
    WssPushStrategy wssPushStrategy;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testPush() throws Exception {
        when(webSocketService.sendMessage(anyLong(), any(WebSocketMessage.class))).thenReturn(false);
//        when(msgNoticeRepository.save(any(S.class))).thenReturn(new S());
        MsgNotice msgNotice = new MsgNotice();
        msgNotice.setId(0L);
        msgNotice.setUid("");
        msgNotice.setNoticeType(MsgNoticeType.BUSINESS);
        msgNotice.setCaseNumber("");
        msgNotice.setCustomerName("");
        msgNotice.setMsgType(NoticeMsgType.APPROVE);
        msgNotice.setMsgName(NoticeMsgName.PAUSE_CASE);
        msgNotice.setMsgContent("");
        msgNotice.setMsgStatus(NoticeMsgStatus.UNREAD);
        msgNotice.setUserId(0L);
        msgNotice.setNoticeTime(new Date());
        msgNotice.setCreatedAt(new Date());
        msgNotice.setUpdatedAt(new Date());
        msgNotice.setIsDelete(0);
        when(msgNoticeRepository.findById(anyLong())).thenReturn(Optional.of(msgNotice));
//        when(msgNoticePushRepository.save(any(S.class))).thenReturn(new S());
//        when(msgNoticePushRepository.findById(any(ID.class))).thenReturn(null);
        WebSocketMessage webSocketMessage = new WebSocketMessage();
        webSocketMessage.setMessageType(MessageType.BACKGROUND);
        webSocketMessage.setMsgId(0L);
        webSocketMessage.setMessageSendType("");
        wssPushStrategy.push(Long.valueOf(1), webSocketMessage);
    }
}