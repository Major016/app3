package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

public enum PersonalType implements EnumMessage {

    @ApiModelProperty("个人")
    PERSONAL,
    @ApiModelProperty("企业")
    ENTERPRISE
}
