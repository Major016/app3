package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

public enum BpmCodeEnum implements EnumMessage{

    // 人员信息调整
    @ApiModelProperty(value = "PERSON_BPM")
    PERSON_BPM,
    // 排班信息调整
    @ApiModelProperty(value = "SCHEDULE_BPM")
    SCHEDULE_BPM,
    // 空流程
    @ApiModelProperty(value = "BLANK_BPM")
    NULL;
}
