package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * DistributeMode
 * @Author: qijigui
 * @Date: 2018-10-08 16:11
 * @Description:
 */
public enum DistributeMode implements EnumMessage {
//自定义数量

    @ApiModelProperty(value = "自定义数量")
    BY_CUSTOMIZE,
    @ApiModelProperty("按金额平均")
    BY_MONEY,
    @ApiModelProperty("按数量平均")
    BY_NUMBER,
    @ApiModelProperty("综合分配")
    BY_INTEGRATE,
    @ApiModelProperty("按催收员配比")
    BY_COLLECTOR_PERCENT,
    @ApiModelProperty(value = "按累计金额")
    BY_TOTAL_MONEY,
    @ApiModelProperty(value = "按累计户数")
    BY_TOTAL_ACCOUNT,

}
