package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: jian.li
 * @Description: 任务状态
 * @Date 2018/11/27
 */
public enum TaskStatus implements EnumMessage {
//正在执行
    @ApiModelProperty(value = "处理中")
    RUNNING,
    @ApiModelProperty(value = "成功")
    SUCCESS,
    @ApiModelProperty(value = "失败")
    FAILURE

}
