package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 可见或不可见的枚举（当前给前端下拉框使用）
 *
 * @author Vinson
 */

public enum ShowOrNot implements EnumMessage {
    @ApiModelProperty(value = "可见")
    YES,
    @ApiModelProperty(value = "不可见")
    NO
}