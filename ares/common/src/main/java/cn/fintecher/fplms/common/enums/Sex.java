package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author
 */
public enum Sex implements EnumMessage {
//男
    @ApiModelProperty("男")
    MALE,
    @ApiModelProperty("女")
    FEMALE,
    @ApiModelProperty("未知")
    UNKNOWN {
        @Override
        public String getMessageKey(Enum<?> e) {
            return "common.unknown";
        }
    }

}
