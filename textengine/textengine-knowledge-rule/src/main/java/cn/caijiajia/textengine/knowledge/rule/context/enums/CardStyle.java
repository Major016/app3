package cn.caijiajia.textengine.knowledge.rule.context.enums;

import lombok.Getter;

/**
 * 前端卡片展示样式枚举
 * <p>
 * 用于 BOT_OPTIONS 消息中指定前端渲染选项列表时的卡片样式。
 *
 * @author chatbotflow
 * @since 2026-04-07
 */
@Getter
public enum CardStyle {

    /** 借款订单卡片 */
    LOAN_ORDER("借款订单"),

    /** 还款记录卡片 */
    REPAYMENT_RECORD("还款记录"),

    /** 会员订单卡片 */
    MEMBER_ORDER("会员订单");

    private final String description;

    CardStyle(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
