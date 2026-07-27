package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: SunHao
 * @Description: 催收反馈枚举类
 * @Date 2018/9/11
 */
public enum FollowupBack implements EnumMessage {
//承诺还款
    @ApiModelProperty("承诺还款")
    PTP,
    @ApiModelProperty("有困难")
    HPTP,
    @ApiModelProperty("资金在途")
    CAPT,
    @ApiModelProperty("第三人代缴")
    OPTP,
    @ApiModelProperty("资金有困难")
    CDLT,
    @ApiModelProperty("恶意欠款")
    EYQK,
    @ApiModelProperty("本人拒绝沟通")
    NOST,
    @ApiModelProperty("第三人留言")
    LMS,
    @ApiModelProperty("无效联络")
    INVALID,
    @ApiModelProperty("信修成功")
    REPAIRED,
    @ApiModelProperty("空号")
    VACANT_NUMBER,
    @ApiModelProperty("停机")
    HALT,
    @ApiModelProperty("关机")
    POWER_OFF,
    @ApiModelProperty("无人接听")
    UNANSWERED,
    @ApiModelProperty("拒接")
    REFUSE,
    @ApiModelProperty("呼入限制")
    CALL_LIMITS,
}
