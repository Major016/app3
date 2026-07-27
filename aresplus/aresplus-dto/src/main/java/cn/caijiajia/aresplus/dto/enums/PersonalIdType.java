package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: jian.li
 * @Description: 证件类型
 * @Date 2018/9/7
 */
public enum PersonalIdType implements EnumMessage {

    @ApiModelProperty("身份证")
    ID_CARD("身份证"),
    @ApiModelProperty("统一社会信用代码")
    CREDIT_CODE("统一社会信用代码"),
    @ApiModelProperty("护照")
    PASS_PORT("护照"),
    @ApiModelProperty("军官证")
    CERTIFICATE_OF_OFFICERS("军官证");

    String value;

    PersonalIdType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
