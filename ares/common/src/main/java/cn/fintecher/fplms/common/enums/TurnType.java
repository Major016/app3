package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: SunHao
 * @Date: 2018-09-25
 * @Description: 流转方式
 */
public enum TurnType implements EnumMessage {
    //手动
    @ApiModelProperty("手动分配")
    MANUAL,
    @ApiModelProperty("系统分配")
    AUTOMATIC,
    @ApiModelProperty(value = "出催")
    OUT_OVERDUE,
    @ApiModelProperty(value = "规则码变化")
    RULE_CODE_CHANGES,
    @ApiModelProperty(value = "月切回收")
    MONTHLY_CUT_RECYCLING,
    @ApiModelProperty(value = "留存到期回收")
    RETENTION_EXPIRES,
    @ApiModelProperty(value = "协催回收")
    ASSIST_EXPIRES,
    @ApiModelProperty(value = "手动回收")
    MANUAL_RECYCLING,
    @ApiModelProperty("客户停催")
    CASE_STOP,
    @ApiModelProperty("委外分案成功")
    OUTER_PASS,
    @ApiModelProperty("委外自动分案成功")
    AUTO_OUTER,
    @ApiModelProperty("委外审核拒绝")
    OUTER_REJECT,
    @ApiModelProperty("委外到期自动回收")
    OUTER_AUTO_RECYCLING,
    @ApiModelProperty("客户到期解禁")
    CUSTOME_STOP_RELIEVE,
    @ApiModelProperty("外呼到期解禁")
    PHONE_STOP_RELIEVE,
    @ApiModelProperty("短信到期解禁")
    SMS_STOP_RELIEVE,
    @ApiModelProperty("外包公司取消分配")
    CANCEL_ALLOT,
    @ApiModelProperty("委外客户回收")
    CASE_RECOVERED,
    @ApiModelProperty("外包公司分案")
    OUTER_DIVISION,
    @ApiModelProperty("预测下P分配")
    FORECAST_P_INTO,
    @ApiModelProperty("预测下P转出")
    FORECAST_P_OUT,
    @ApiModelProperty("离线人案匹配")
    MODEL_AUTO,
    @ApiModelProperty("智能推荐池下p转入")
    POOLMODE_P_INTO,
    @ApiModelProperty("智能推荐池下p转出")
    POOLMODE_P_OUT,
    @ApiModelProperty("智能推荐收藏案件")
    MANUAL_CLAIM,
    @ApiModelProperty("智能推荐转出")
    POOLMODE_OUT,
    @ApiModelProperty("案件继承")
    CASE_INHERIT,
    @ApiModelProperty("AI转人工")
    AI_TO_MANUAL,
    @ApiModelProperty("调解案件结案")
    MEDIATION_CLOSE,
    @ApiModelProperty("调解案件过期")
    MEDIATION_OVERDUE,
}
