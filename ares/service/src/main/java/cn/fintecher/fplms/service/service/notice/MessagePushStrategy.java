package cn.fintecher.fplms.service.service.notice;

import cn.fintecher.fplms.common.model.WebSocketMessage;

public interface MessagePushStrategy {
    void push(Long userId, WebSocketMessage message);
}
