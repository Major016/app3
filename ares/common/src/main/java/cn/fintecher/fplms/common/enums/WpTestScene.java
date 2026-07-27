package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;

/**
 * 工作手机测试场景
 */
@Getter
public enum WpTestScene implements EnumMessage{

    @ApiModelProperty("封卡")
    SIM("SIM", "封卡"),

    @ApiModelProperty("模版")
    TMPLT("TMPLT", "模版"),
    ;



    String code;
    String value;

    WpTestScene(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public String getValue() {
        return value;
    }

}
