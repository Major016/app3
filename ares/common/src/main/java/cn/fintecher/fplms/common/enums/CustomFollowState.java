package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * CustomFollowState
 *
 * @Author: chenxiang.xuan
 * @Date: 2021 /3/24
 * @Version: 1.0
 * @Description:
 */
public enum CustomFollowState implements EnumMessage {
    /**
     * Wait custom follow state.
     */
    @ApiModelProperty("待请求")
    WAIT("待请求"),

    /**
     * Already custom follow state.
     */
    @ApiModelProperty("已入催")
    ALREADY("已入催"),

    /**
     * Failed custom follow state.
     */
    @ApiModelProperty("请求失败")
    FAILED("请求失败"),;


    private final String value;

    CustomFollowState(String value) {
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
