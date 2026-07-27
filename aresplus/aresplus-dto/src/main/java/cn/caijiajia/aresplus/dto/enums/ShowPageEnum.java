package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

public enum ShowPageEnum implements EnumMessage {
    @ApiModelProperty(value = "可见")
    YES("YES", "可见"),
    @ApiModelProperty(value = "不可见")
    NO("NO", "不可见")


    ;
    String code;
    String desc;

    ShowPageEnum(String code, String desc) {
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
