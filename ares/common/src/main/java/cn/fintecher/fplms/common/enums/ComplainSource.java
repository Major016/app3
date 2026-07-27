package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 投诉来源
 */
public enum ComplainSource implements EnumMessage {
    @ApiModelProperty("所有")
    ALL("所有"),
    @ApiModelProperty("银监")
    BANK_SUPERVISE("银监"),
    @ApiModelProperty("客服")
    CUST_SERVICE("客服");

    String value;

    ComplainSource(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
