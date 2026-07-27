package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * CustomFollowMode
 *
 * @Author: chenxiang.xuan
 * @Date: 2021 /3/24
 * @Version: 1.0
 * @Description:
 */
public enum CustomFollowMode implements EnumMessage {

    /**
     * Account number custom follow mode.
     */
    @ApiModelProperty("账户号")
    ACCOUNT_NUMBER("账户号"),

    /**
     * Personal number custom follow mode.
     */
    @ApiModelProperty("客户号")
    PERSONAL_NUMBER("客户号");

    private final String value;

    CustomFollowMode(String value) {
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
