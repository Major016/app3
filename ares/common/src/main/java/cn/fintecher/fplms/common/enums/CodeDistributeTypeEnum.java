package cn.fintecher.fplms.common.enums;


import io.swagger.annotations.ApiModelProperty;

/**
 * CodeDistributeTypeEnum
 * @author
 * 调账类型
 */
public enum CodeDistributeTypeEnum implements EnumMessage {

    @ApiModelProperty("算法预分配")
    PRE_ALGORITHM_DISTRIBUTE,

    @ApiModelProperty("智能推荐")
    SMART_RECOMMEND,

    @ApiModelProperty("离线模型算法")
    OFF_LINE_MODEL

}
