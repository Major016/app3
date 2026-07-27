package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: chenxiang.xuan
 * @Date: 2021/3/24
 * @Version: 1.0
 * @Description:
 */
public enum CustomFollowType implements EnumMessage {

    @ApiModelProperty("入催")
    IN("入催"),

    @ApiModelProperty("出催")
    OUT("出催"),;


    private final String value;

    CustomFollowType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
