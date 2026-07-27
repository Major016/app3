package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * CloseReason
 * @Auther: xiaqun
 * @Description:
 * @Date: 15:39 2021/2/27
 */
public enum CloseReason implements EnumMessage {

    @ApiModelProperty("调解")
    MEDIATE,
    @ApiModelProperty("和解")
    COMPROMISE,
    @ApiModelProperty("撤诉")
    NOLLE,
    @ApiModelProperty("其他")
    OTHER
}
