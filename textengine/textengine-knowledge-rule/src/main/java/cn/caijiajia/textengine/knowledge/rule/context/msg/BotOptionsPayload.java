package cn.caijiajia.textengine.knowledge.rule.context.msg;

import cn.caijiajia.textengine.knowledge.rule.context.enums.CardStyle;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 机器人选项回复消息体（快捷选项列表）
 * <p>
 * 支持表格化展示，包含表头和可选项列表。
 * 前端根据 header 渲染表格列标题，options 渲染每行数据。
 *
 * @author chatbotflow
 * @since 2026-03-24
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BotOptionsPayload {

    /** 引导文案（如"请选择订单："） */
    private String guideText;

    /** 前端卡片展示样式（如 LOAN_ORDER、REPAYMENT_RECORD、MEMBER_ORDER） */
    private CardStyle cardStyle;

    /** 表头列名列表（如["订单号", "还款时间", "还款金额"]） */
    private List<String> header;

    /** 选项列表 */
    private List<Option> options;

    /**
     * 单个选项
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Option {

        /** 选项唯一标识（如订单号） */
        private String pk;

        /** 选项各列的值，与 header 列顺序对应 */
        private List<String> values;
    }
}
