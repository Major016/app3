package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 还款方式
 * @program: fplms-server
 * @description: 还款方式
 * @author: fan.cheng
 * @create: 2019/12/5 16:32
 */
public enum CaseRepaymentMethod implements EnumMessage {
    //人工创建
    @ApiModelProperty(value = "人工创建")
    INPUT_REPAYMENT,
    @ApiModelProperty(value = "系统推送")
    SYSTEM_REPAYMENT
}
