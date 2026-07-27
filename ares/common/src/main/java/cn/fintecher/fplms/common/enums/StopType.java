package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

public enum StopType implements EnumMessage{

    @ApiModelProperty("停呼电话")
    STOP_PHONE("停呼电话"),

    @ApiModelProperty("停呼客户")
    STOP_CUSTOMER("停呼客户");

    String desc;
    StopType(String desc) {
        this.desc = desc;
    }
}
