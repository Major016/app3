package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.common.enums.MessageType;
import cn.fintecher.fplms.common.enums.MsgNoticeType;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

import javax.annotation.Resource;
import java.security.Principal;

/**
 * WebSocketListener
 * sse 以后不走这里 要删除
 * @author shijianpeng
 */
@Component
public class WebSocketListener {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private MsgNoticeService msgNoticeService;

    /**
     * 监听客户端订阅事件
     *
     * @param event 订阅事件对象
     */
    @EventListener
    public void handleSubscription(SessionSubscribeEvent event) {
        Principal principal = event.getUser();
        if (null == principal) {
            logger.info("websocket subscribeEvent principal is null");
            return;
        }
        Long userId = this.getUserId(principal);
        if (userId == null) {
            logger.info("websocket subscribeEvent,name:{}", principal.getName());
            return;
        }
        msgNoticeService.sendMessageToWeb(userId, MessageType.TASK_NOTICE, MsgNoticeType.TASK);
        msgNoticeService.sendMessageToWeb(userId, MessageType.BUSINESS_NOTICE, MsgNoticeType.BUSINESS);
        msgNoticeService.sendMessageToWeb1(userId);
    }

    /**
     * 获取UserId
     *
     * @param principal principal
     * @return Long
     */
    private Long getUserId(Principal principal) {
        String name = principal.getName();
        if (StringUtils.isBlank(name)) {
            return null;
        }
        Long userId = null;
        try {
            userId = Long.parseLong(name);
        } catch (NumberFormatException e) {
            logger.error("error,name:{}", name, e);
        }
        return userId;
    }
}
