package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

import java.lang.annotation.Retention;

/**
 * @ClassName TriggerAction
 * @Description TODD
 * @Author xixi.wang
 * @Date 2020/2/14
 * 触发动作
 **/
public enum TriggerAction implements EnumMessage{
    @ApiModelProperty(value = "API")
    API,
    @ApiModelProperty(value = "Excel导入")
    EXCEL,
    @ApiModelProperty(value = "手动分案")
    MANUAL_DISTRIBUTE,
    @ApiModelProperty(value = "自动分案")
    AUTOMATIC_DISTRIBUTE,
    @ApiModelProperty(value = "手动回收")
    MANUAL_RECOVERY,
    @ApiModelProperty(value = "自动回收")
    AUTOMATIC_RECOVERY,
    @ApiModelProperty(value = "回收待分配")
    RECOVERY_WAIT_DISTRIBUTE,
    @ApiModelProperty(value = "委托方回收")
    PRINCIPAL_MANUAL_RECOVERY,
    @ApiModelProperty(value = "停催")
    PAUSE,
    @ApiModelProperty(value = "停催激活")
    PAUSE_ACTIVATION,
    @ApiModelProperty(value = "移入待分配")
    WAIT_DISTRIBUTE,
    @ApiModelProperty(value = "归C")
    BACK_C,
    @ApiModelProperty(value = "结清")
    PAYOFF,
    @ApiModelProperty(value = "申请流转")
    TURN_CASE,
    @ApiModelProperty(value = "申请枪案共享")
    GRAB_CASE,
    @ApiModelProperty(value = "申请枪案")
    APPLY_GRAB_CASE,
    @ApiModelProperty(value = "核销")
    VERIFIER,
    @ApiModelProperty(value = "出催")
    OUT_OVERDUE,
    @ApiModelProperty(value = "规则码变化")
    RULE_CODE_CHANGES,
    @ApiModelProperty(value = "月切回收")
    MONTHLY_CUT_RECYCLING,
    @ApiModelProperty(value = "留存到期回收")
    RETENTION_EXPIRES,
    @ApiModelProperty(value = "协催回收")
    ASSIST_EXPIRES

}
