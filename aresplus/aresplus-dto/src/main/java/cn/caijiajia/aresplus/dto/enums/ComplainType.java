package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 投诉类型
 */
public enum ComplainType implements EnumMessage {
    @ApiModelProperty("所有")
    ALL("所有"),
    @ApiModelProperty("态度类")
    MANNER("态度类"),
    @ApiModelProperty("服务类")
    SERVICE("服务类"),
    @ApiModelProperty("收费类")
    CHARGE("收费类");

    String value;

    ComplainType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
