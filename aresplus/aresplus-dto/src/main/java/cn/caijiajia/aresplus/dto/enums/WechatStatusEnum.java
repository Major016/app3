package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 微信状态枚举
 */
public enum WechatStatusEnum implements EnumMessage {
    @ApiModelProperty("好友")
    FRIEND,
    @ApiModelProperty("好友删除")
    DEL_FRIEND,
    @ApiModelProperty("不是好友")
    NOT_FRIEND
}
