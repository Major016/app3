package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * CustomFollowType
 *
 * @Author: chenxiang.xuan
 * @Date: 2021 /3/24
 * @Version: 1.0
 * @Description:
 */
public enum CustomFollowType implements EnumMessage {

    /**
     * In custom follow type.
     */
    @ApiModelProperty("入催")
    IN("入催"),

    /**
     * Out custom follow type.
     */
    @ApiModelProperty("出催")
    OUT("出催"),;


    private final String value;

    CustomFollowType(String value) {
        this.value = value;
    }

    /**
     * Gets value.
     *
     * @return the value
     */
    public String getValue() {
        return value;
    }
}
