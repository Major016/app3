package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 是否发送消息
 *
 * @author shijianpeng
 */
public enum SendMsgFlag implements EnumMessage {
    @ApiModelProperty("是")
    Y,
    @ApiModelProperty("否")
    N,
}
