package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Auther: xiaqun
 * @Description: 标签层级
 * @Date: 10:51 上午 2020/11/18
 */
public enum TagLevel implements EnumMessage {
    @ApiModelProperty(value = "AT")
    AT,
    @ApiModelProperty(value = "CT")
    CT
}
