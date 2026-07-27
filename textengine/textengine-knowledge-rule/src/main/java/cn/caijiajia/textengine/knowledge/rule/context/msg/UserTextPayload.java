package cn.caijiajia.textengine.knowledge.rule.context.msg;

import lombok.Data;

import java.util.List;

/**
 * 用户文本消息体
 *
 * @author chatbotflow
 * @since 2026-03-20
 */
@Data
public class UserTextPayload {

    /** 文本内容 */
    private String content;
}
