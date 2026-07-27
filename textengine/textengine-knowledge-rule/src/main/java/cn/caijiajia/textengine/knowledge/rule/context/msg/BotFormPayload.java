package cn.caijiajia.textengine.knowledge.rule.context.msg;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 机器人表单回复消息体（词槽收集表单）
 * <p>
 * 用于词槽收集和信息确认场景。
 * - enumable=true 时：前端渲染为选项按钮（如"是"/"否"）
 * - enumable=false 时：前端渲染为输入框，使用 regex 校验格式
 *
 * @author chatbotflow
 * @since 2026-03-24
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BotFormPayload {

    /** 引导文案（如"是不是你需要的xxxx?"） */
    private String guideText;

    /** 是否可枚举（true=选项列表，false=自由输入） */
    private Boolean enumable;

    /** 可选项列表（enumable=true 时有值） */
    private List<String> options;

    /** 格式校验正则表达式（enumable=false 时有值） */
    private String regex;
}
