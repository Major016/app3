package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 案件标记
 * @Author: jian.li
 * @Description: 案件标记
 * @Date 2018/9/26
 */
public enum CaseMark implements EnumMessage {
//无色
    @ApiModelProperty(value = "无色")
    NONE,
    @ApiModelProperty(value = "红色")
    RED,
    @ApiModelProperty(value = "蓝色")
    BLUE,
    @ApiModelProperty(value = "绿色")
    GREEN
}
