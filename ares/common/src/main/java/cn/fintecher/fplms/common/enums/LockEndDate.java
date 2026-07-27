package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Description 锁定到期日期
 * @Date 2020/11/18 10:54
 **/
public enum LockEndDate implements EnumMessage{

    @ApiModelProperty("不锁定")
    OFF,
    @ApiModelProperty("锁定至下一个还款日")
    NEXT,
    @ApiModelProperty("锁定至第X个自然月")
    MONTH,
    @ApiModelProperty("锁定至第X个自然日")
    DAY,
    @ApiModelProperty("锁定至某个日期")
    SOME,
    @ApiModelProperty("锁定至第X月第X号")
    MONTH_DAY,
    @ApiModelProperty("N天" )
    N_DAY,
    @ApiModelProperty("自然月固定日")
    DAY_OF_MONTH,
    @ApiModelProperty("逾期天数")
    OVERDUE_DAYS


}
