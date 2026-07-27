package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * DataStatus
 * @ClassName DataStatus
 * @Description TODD
 * @Author fan.cheng
 * @Date 2019/8/8 13:49
 **/
public enum DataStatus implements EnumMessage {
//有效
    @ApiModelProperty("有效")
    EFFECTIVE,

    @ApiModelProperty("无效")
    INVALID

}
