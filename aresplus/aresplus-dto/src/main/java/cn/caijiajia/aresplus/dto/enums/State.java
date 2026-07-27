package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Description 非延滞账户是否参与配平
 * @Date 2020/11/18 11:19
 **/
public enum State implements EnumMessage {

    @ApiModelProperty("是")
    YES("是"),
    @ApiModelProperty("否")
    NO("否");

    String value;

    State(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
