package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author:peishouwen
 * @Desc: 消息类型
 * @Date:Create in 16:55 2018/7/28
 */
public enum ReminderMsgType implements EnumMessage {
    //案件导入提醒
    @ApiModelProperty(value = "案件导入提醒")
    CASE_IMPORT,
    @ApiModelProperty(value = "承诺还款提醒")
    PTP_REMINDER,
    @ApiModelProperty(value = "开庭时间提醒")
    LEGAL_COMEUPTIME,
    @ApiModelProperty(value = "执行时效时间提醒")
    LEGAL_EFFECTIVEDATE,
}
