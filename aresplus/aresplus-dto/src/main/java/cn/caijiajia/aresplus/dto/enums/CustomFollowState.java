package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: chenxiang.xuan
 * @Date: 2021/3/24
 * @Version: 1.0
 * @Description:
 */
public enum CustomFollowState implements EnumMessage {
    @ApiModelProperty("待请求")
    WAIT("待请求"),

    @ApiModelProperty("已入催")
    ALREADY("已入催"),

    @ApiModelProperty("请求失败")
    FAILED("请求失败"),;


    private final String value;

    CustomFollowState(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
