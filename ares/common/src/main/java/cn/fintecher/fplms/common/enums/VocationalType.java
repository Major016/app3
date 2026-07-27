package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * VocationalType
 * @Description:
 * @Author: YongJingChuan
 * @Since: 2019/9/27 17:07
 */
public enum VocationalType  implements EnumMessage {

    @ApiModelProperty("正常")
    NORMAL,

    @ApiModelProperty("新入职")
    NEW_RECRUITS,

    @ApiModelProperty("孕妇")
    PREGNANT_WOMAN
}
