package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * CommonFlag
 *
 * @author jian.li
 */
public enum CommonFlag implements EnumMessage {
    /**
     * 是
     */
    @ApiModelProperty("是")
    YES(1, "1", "是"),
    /**
     * 否
     */
    @ApiModelProperty("否")
    NO(0, "0", "否"),
    /**
     * 否
     */
    @ApiModelProperty("已使用")
    USED(2, "2", "已使用");

    private final Integer code;
    private final String codeStringValue;
    private final String Desc;

    CommonFlag(Integer code, String codeStringValue, String desc) {
        this.code = code;
        this.codeStringValue = codeStringValue;
        Desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getCodeStringValue() {
        return codeStringValue;
    }

    public String getDesc() {
        return Desc;
    }
}
