package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 投诉人类型
 */
public enum ComplainPersonType implements EnumMessage {
    @ApiModelProperty("所有")
    ALL("所有"),
    @ApiModelProperty("本人")
    SELF("本人"),
    @ApiModelProperty("非本人")
    NOT_SELF("非本人");
    String value;

    ComplainPersonType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
