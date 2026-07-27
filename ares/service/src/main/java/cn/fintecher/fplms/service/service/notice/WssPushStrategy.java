package cn.fintecher.fplms.service.service.notice;

import cn.fintecher.fplms.common.enums.MessageType;
import cn.fintecher.fplms.common.enums.MsgNoticeType;
import cn.fintecher.fplms.common.enums.NoticeMsgStatus;
import cn.fintecher.fplms.common.model.WebSocketMessage;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.entity.domain.MsgNoticePush;
import cn.fintecher.fplms.service.repository.MsgNoticePushRepository;
import cn.fintecher.fplms.service.repository.MsgNoticeRepository;
import cn.fintecher.fplms.service.service.WebSocketService;
import cn.fintecher.fplms.service.service.enums.PushStatusEnum;
import cn.fintecher.fplms.service.service.enums.PushTypeEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class WssPushStrategy implements MessagePushStrategy{

    @Autowired
    private WebSocketService webSocketService;
    @Autowired
    private MsgNoticeRepository msgNoticeRepository;

    @Autowired
    private MsgNoticePushRepository msgNoticePushRepository;
    @Override
    public void push(Long userId, WebSocketMessage message) {

        boolean bool = webSocketService.sendMessage(userId,message);
        //发送成功
        if(bool){
            return ;
        }
        //过滤空的msgId
        if(message.getMsgId()==null){
            return;
        }
        //查询msg信息
        Optional<MsgNotice> opt = msgNoticeRepository.findById(message.getMsgId());
        if (!opt.isPresent()){
            return;
        }
        //排除非BUSINESS得，非未读的
        MsgNotice msgNotice = opt.get();
        if(!msgNotice.getNoticeType().equals(MsgNoticeType.BUSINESS)|| !msgNotice.getMsgStatus().equals(NoticeMsgStatus.UNREAD)){
            return ;
        }
        MsgNoticePush msgNoticePush = new MsgNoticePush();
        msgNoticePush.setCaseNumber(StringUtils.isBlank(msgNotice.getCaseNumber())?"-999":msgNotice.getCaseNumber());
        msgNoticePush.setMsgName(msgNotice.getMsgName().name());
        msgNoticePush.setPushStatus(PushStatusEnum.NOT_PUSHED.name());
        msgNoticePush.setUserId(msgNotice.getUserId());
        msgNoticePush.setMsgId(message.getMsgId());
        msgNoticePush.setNoticeTime(msgNotice.getNoticeTime());
        msgNoticePushRepository.save(msgNoticePush);






    }
}
