package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 调账状态
 * @Author: qijigui
 * @Date: 2018-09-18 11:44
 * @Description: 调账状态
 */
public enum AdjustStatus implements EnumMessage {
//待审核
    @ApiModelProperty("待审核")
    WAIT_CHECK,
    //调账成功
    @ApiModelProperty("调账成功")
    CHECK_SUCCESS,
    //调账失败
    @ApiModelProperty("调账失败")
    CHECK_FAILURE

}
