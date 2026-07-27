package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * AssistStatus
 * @author: qijigui
 * @Date: 2018-10-13 15:36
 * @Description:
 */
public enum AssistStatus implements EnumMessage {
//协催中
    @ApiModelProperty("协催中")
    ASSISTING,
    @ApiModelProperty("协催结束")
    ASSIST_OVER,
    @ApiModelProperty("委外诉讼回收")
    LAWER_RETURN

}
