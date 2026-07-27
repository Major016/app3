package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * CheckStatus
 * @Author: qijigui
 * @Date: 2018-09-18 09:28
 * @Description: 对账审核状态
 */
public enum CheckStatus implements EnumMessage {
//对账成功
    @ApiModelProperty("对账成功")
    CHECK_SUCCESS,
    @ApiModelProperty("待对账")
    WAIT_CHECK,
    @ApiModelProperty("对账失败")
    CHECK_FAILURE

}
