package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: chenxiang.xuan
 * @Date: 2021/3/24
 * @Version: 1.0
 * @Description:
 */
public enum CustomFollowMode implements EnumMessage {

    @ApiModelProperty("账户号")
    ACCOUNT_NUMBER("账户号"),

    @ApiModelProperty("客户号")
    PERSONAL_NUMBER("客户号");

    private final String value;

    CustomFollowMode(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
