package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;

/**
 * CallServiceType
 */
@Getter
public enum CallServiceType  implements EnumMessage{

    @ApiModelProperty("度言")
    DUYAN("duyan", "度言"),

    @ApiModelProperty("亿讯")
    GENESYS("genesys", "亿讯"),

    @ApiModelProperty("奥创")
    AOCHUANG("aochuang", "奥创"),

    @ApiModelProperty("奥创云手机")
    AOCHUANG_CLOUD("aochuang_cloud", "奥创"),

    @ApiModelProperty("自研呼叫中心")
    HECC("hecc", "自研"),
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
