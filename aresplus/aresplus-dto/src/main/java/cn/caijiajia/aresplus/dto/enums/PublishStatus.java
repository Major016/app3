package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 系统消息状态
 */
public enum PublishStatus implements EnumMessage {
    @ApiModelProperty("未发布")
    NOT_PUBLISH,
    @ApiModelProperty("发布中")
    PUBLISHING,
    @ApiModelProperty("终止")
    INVALID,
}
