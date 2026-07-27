package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 投诉模块
 */
public enum ComplainModule implements EnumMessage {
    @ApiModelProperty("自催")
    SELF("自催"),
    @ApiModelProperty("外包")
    OUTER("外包"),
    @ApiModelProperty("AI")
    AI("AI"),
    @ApiModelProperty("法诉")
    LAWSUIT("法诉"),
    @ApiModelProperty("轻渠道")
    LIGHT_CHANNEL("轻渠道");

    String value;

    ComplainModule(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
