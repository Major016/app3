package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 坐席辅助类型
 */
public enum CallAssistType implements EnumMessage {
    @ApiModelProperty("实时辅助")
    SYNC_ASSIST,
    @ApiModelProperty("离线辅助")
    OFFINE_ASSIST,
    @ApiModelProperty("不参与")
    NO_ASSIST
}
