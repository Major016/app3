package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: qijigui
 * @Date: 2018-09-27 16:36
 * @Description:
 */
public enum VerifyStatus implements EnumMessage {
//待核销
    @ApiModelProperty("待核销")
    WAIT_VERIFY,

    @ApiModelProperty("已核销")
    VERIFIED,

    @ApiModelProperty("核销关闭")
    SHUT_DOWN

}
