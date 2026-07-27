package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 是否枚举（通用）
 *
 * @author Vinson
 */
public enum YesNoEnum implements EnumMessage {
    /**
     * 是
     */
    @ApiModelProperty("是")
    Y,
    /**
     * 否
     */
    @ApiModelProperty("否")
    N;

    YesNoEnum() {
    }

}
