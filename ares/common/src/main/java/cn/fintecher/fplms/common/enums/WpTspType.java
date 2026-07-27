package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;

/**
 * 运营商类型
 */
@Getter
public enum WpTspType implements EnumMessage{

    @ApiModelProperty("中国移动")
    CMCC("CMCC", "中国移动"),

    @ApiModelProperty("中国电信")
    CT("CT", "中国电信"),

    @ApiModelProperty("中国联通")
    CU("CU", "中国联通"),
    ;



    String code;
    String value;

    WpTspType(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public String getValue() {
        return value;
    }

}
