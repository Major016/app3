package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * EndType
 * @Author: SunHao
 * @Description: 结案方式枚举类
 * @Date 2018/9/11
 */
public enum EndType implements EnumMessage {
    //已还款
    @ApiModelProperty("已还款")
    REPAID,
    @ApiModelProperty("司法结案")
    JUDGMENT_CLOSED,
    @ApiModelProperty("债主死亡")
    CREDITOR_DIED,
    @ApiModelProperty("批量结案")
    BATCH_CLOSURE,
    @ApiModelProperty("委外结案")
    OUTSIDE_CLOSED,
    @ApiModelProperty("核销结案")
    CLOSE_CASE
}
