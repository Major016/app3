package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;

/**
 * 工作手机测试类型
 */
@Getter
public enum WpTestType implements EnumMessage{

    @ApiModelProperty("短信")
    SMS("SMS", "短信"),

    @ApiModelProperty("话务")
    CALL("CALL", "话务"),
    ;



    String code;
    String value;

    WpTestType(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public String getValue() {
        return value;
    }

}
