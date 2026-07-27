package cn.caijiajia.textengine.mq.msg;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 意图消息
 *
 * @author yaosongbing
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IntentionMsg {

    /**
     * 会话id
     */
    private String sessionId;

    /**
     * 消息id
     */
    private String messageId;

    /**
     * 意图
     */
    private String intention;

}
