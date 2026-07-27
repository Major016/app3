package cn.caijiajia.textengine.knowledge.rule.context.msg;

import lombok.Data;

import java.util.List;

/**
 * 用户选择回复消息体（快捷选项）
 *
 * @author chatbotflow
 * @since 2026-03-20
 */
@Data
public class UserSelectionReplyPayload {

    /** 选中的选项 */
    private String selectedOption;

    /** 表头列名列表（如["订单号", "还款时间", "还款金额"]） */
    private List<String> header;

    /** 选项 */
    private BotOptionsPayload.Option option;
}
