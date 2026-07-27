package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

public enum VocationalType  implements EnumMessage {

    @ApiModelProperty("正常")
    NORMAL,

    @ApiModelProperty("新入职")
    NEW_RECRUITS,

    @ApiModelProperty("孕妇")
    PREGNANT_WOMAN
}
