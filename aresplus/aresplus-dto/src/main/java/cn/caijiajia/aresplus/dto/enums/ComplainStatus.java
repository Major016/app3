package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 投诉状态
 */
public enum ComplainStatus implements EnumMessage {
    @ApiModelProperty("待处理")
    WAIT("待处理"),
    @ApiModelProperty("跟进中")
    HANDLING("跟进中"),
    @ApiModelProperty("结案(接收)")
    OVER_Y("结案(接收)"),
    @ApiModelProperty("结案(不接受)")
    OVER_N("结案(不接受)");

    String value;

    ComplainStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
