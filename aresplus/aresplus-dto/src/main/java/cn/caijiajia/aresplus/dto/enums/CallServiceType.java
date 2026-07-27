package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;

@Getter
public enum CallServiceType implements EnumMessage{

    @ApiModelProperty("度言")
    DUYAN("duyan", "度言"),

    @ApiModelProperty("亿讯")
    GENESYS("genesys", "亿讯"),

    @ApiModelProperty("自研会叫中心")
    HECC("hecc", "自研呼叫中心"),


    ;



    String code;
    String value;

    CallServiceType(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public String getValue() {
        return value;
    }

}
