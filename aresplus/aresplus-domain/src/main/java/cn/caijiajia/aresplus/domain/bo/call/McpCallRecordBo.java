package cn.caijiajia.aresplus.domain.bo.call;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 通话记录
 * <p>
 * 对应 ares 工作台的通话流水信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "通话记录")
public class McpCallRecordBo {
    /**
     * 通话ID
     */
    @ApiModelProperty(value = "通话ID", example = "02b0baa3c0bd47198ef5c1a9019604822")
    private String callId;
    /**
     * 拨打时间
     * <p>
     * 对应 ares 工作台通话流水的"拨打时间"字段
     */
    @ApiModelProperty(value = "拨打时间", example = "2025-11-28 10:30:00")
    private Date callTime;

    /**
     * 呼叫类型
     * <p>
     * 对应 ares 工作台通话流水的"呼叫类型"字段
     * 例如: 呼出、呼入
     */
    @ApiModelProperty(value = "呼叫类型", example = "呼出")
    private String callType;

    /**
     * 社会关系
     * <p>
     * 对应 ares 工作台通话流水的"社会关系"字段
     * 例如: 本人、配偶、朋友
     */
    @ApiModelProperty(value = "社会关系", example = "本人")
    private String relationship;

    /**
     * 电话码(AI识别)
     * <p>
     * 对应 ares 工作台通话流水的"电话码(AI识别)"字段
     * 例如: 三方转告、本人承诺还款
     */
    @ApiModelProperty(value = "电话码(AI识别)", example = "本人承诺还款")
    private String phoneCode;

    /**
     * 人工催记
     * <p>
     * 对应 ares 工作台通话流水的"催记"字段
     * 催收人员手动填写的催收记录
     */
    @ApiModelProperty(value = "人工催记", example = "客户表示将于本周五还款")
    private String manualNote;

    /**
     * AI催记
     * <p>
     * 对应 ares 工作台通话流水的"催记(AI识别)"字段
     * AI 自动识别生成的催收记录
     */
    @ApiModelProperty(value = "AI催记", example = "AI识别: 客户承诺还款,态度良好")
    private String aiNote;
}
