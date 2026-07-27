package cn.caijiajia.textengine.knowledge.rule.context.msg;

import lombok.Data;

/**
 * 用户表单回复消息体（词槽填充）
 *
 * @author chatbotflow
 * @since 2026-03-20
 */
@Data
public class UserFormReplyPayload {

    /** 用户回复内容 */
    private String content;
}
