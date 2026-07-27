package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 场景枚举
 * @Description: 场景枚举
 */
public enum BizScenesEnum implements EnumMessage {
    @ApiModelProperty(value = "工单")
    GONGDAN,
    @ApiModelProperty(value = "电催")
    TEL,
    @ApiModelProperty(value = "回拨")
    CALL_BACK,
    @ApiModelProperty(value = "手工输入")
    FREE_TEL,
    @ApiModelProperty(value = "失联修复")
    SLFZ,


}
