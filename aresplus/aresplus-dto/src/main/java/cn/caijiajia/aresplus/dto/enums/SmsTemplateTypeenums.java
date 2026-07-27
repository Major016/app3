package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

public enum SmsTemplateTypeenums {


    @ApiModelProperty(value = "手动发送")
    MANUAL("MANUAL", "手动发送"),

    @ApiModelProperty(value = "自动批量发送")
    AUTOMATIC("AUTOMATIC", "自动批量发送"),

    ;

    String code;
    String desc;

    SmsTemplateTypeenums(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
