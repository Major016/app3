package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;


public enum SmsPrivatizationEnum {

    @ApiModelProperty(value = "私有短信")
    PRIVATE("PRIVATE","私有短信"),
    @ApiModelProperty(value = "公有短信")
    PUBLIC("PUBLIC","公有短信");


    String code;
    String desc;

    SmsPrivatizationEnum(String code, String desc) {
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
