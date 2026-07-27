package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author
 * Created by huyanmin on 2018/7/6.
 * 电话等级
 */
public enum PhoneRank implements EnumMessage {

    @ApiModelProperty("一级")
    MOBILE1("一级"),
    @ApiModelProperty("二级")
    MOBILE2("二级"),
    @ApiModelProperty("三级")
    MOBILE3("三级"),
    @ApiModelProperty("四级")
    MOBILE4("四级");

    private final String value;

    PhoneRank(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
