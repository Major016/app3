package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: chengyuanbo
 * @Description: 产品类型枚举
 * @Date 2020/11/23
 */
public enum OverdueProductType implements EnumMessage {
    @ApiModelProperty("信用卡")
    CREDIT_CARD("信用卡"),
    @ApiModelProperty("车贷")
    CAR_LOAN("车贷"),
    @ApiModelProperty("房贷")
    HOUSING_OAN("房贷");

    private String name;

    OverdueProductType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
