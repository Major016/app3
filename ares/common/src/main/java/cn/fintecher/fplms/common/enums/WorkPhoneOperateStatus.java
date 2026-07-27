package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * WorkPhoneOperateStatus
 * @Author: jian.li
 * @Description: 审批状态
 * @Date 2018/9/28
 */
public enum WorkPhoneOperateStatus implements EnumMessage {
    //待审批
    @ApiModelProperty(value = "初始化")
    INIT,
    @ApiModelProperty(value = "处理中")
    PROCESSING,
    @ApiModelProperty(value = "成功")
    SUCCESS,
    @ApiModelProperty(value = "失败")
    FAILED;

}
