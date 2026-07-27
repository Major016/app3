package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: jian.li
 * @Description: 公共有无标识
 * @Date 2018/9/25
 */
public enum HaveNotFlag implements EnumMessage {
    @ApiModelProperty("有")
    YES,
    @ApiModelProperty("无")
    NO
}
