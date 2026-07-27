package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 新增规则剔除时，规则剔除类型
 */
public enum StrategyEliminateType implements EnumMessage {
    @ApiModelProperty("坐席剔除")
    SEAT_ELIMINATE("坐席剔除"),
    @ApiModelProperty("自动剔除")
    AUTO_ELIMINATE("自动剔除"),
    @ApiModelProperty("全部剔除")
    SEAT_AUTO_ELIMINATE("全部剔除");

    String value;

    StrategyEliminateType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
