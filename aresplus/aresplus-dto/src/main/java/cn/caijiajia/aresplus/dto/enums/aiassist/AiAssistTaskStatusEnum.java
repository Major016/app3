package cn.caijiajia.aresplus.dto.enums.aiassist;

import io.swagger.annotations.ApiModelProperty;

/**
 * 任务状态
 */
public enum AiAssistTaskStatusEnum {
    @ApiModelProperty(value = "成功")
    SUCCESS,
    @ApiModelProperty(value = "运行中")
    RUNNING,
    @ApiModelProperty(value = "失败")
    FAIL,
    @ApiModelProperty(value = "初始化")
    INIT,

    @ApiModelProperty(value = "取消")
    CANCEL
}
