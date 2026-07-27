package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

public enum ProfessionalStatus implements EnumMessage{

    @ApiModelProperty("在职")
    ONTHEJOB,
    @ApiModelProperty("离职")
    DIMISSION
}
