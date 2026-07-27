package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * DateDimension
 * @Author: qijigui
 * @CreateDate: 2018/12/26$ 15:25$
 * @Description:
 */
public enum DateDimension implements EnumMessage {
//年
    @ApiModelProperty("年")
    YEAR,
    @ApiModelProperty("月")
    MONTH,
    @ApiModelProperty("周")
    WEEK

}
