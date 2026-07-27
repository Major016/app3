package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

public enum SmsTemplateChannelEnum {



    @ApiModelProperty("原始渠道")
    ORIGINAL("ORIGINAL","原始渠道"),


    @ApiModelProperty("奥创工作手机")
    AO_CHUANG("AO_CHUANG", "奥创工作手机"),

    @ApiModelProperty("云手机")
    AOCHUANG_CLOUD("AOCHUANG_CLOUD", "云手机"),



    ;

    String code;
    String desc;

    SmsTemplateChannelEnum(String code, String desc) {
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
