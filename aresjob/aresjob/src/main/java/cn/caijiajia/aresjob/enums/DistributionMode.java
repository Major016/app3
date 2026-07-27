package cn.caijiajia.aresjob.enums;

import io.swagger.annotations.ApiModelProperty;

public enum DistributionMode implements EnumMessage {

    @ApiModelProperty("本次分配平均")
    NEW_AVERAGE,
    @ApiModelProperty("户数均分")
    MONTH_AVERAGE,
    @ApiModelProperty("固值+比例")
    FIXED_RATIO,
    @ApiModelProperty("户数均分")
    NUMBER_AVERAGE,
    @ApiModelProperty("户数注水")
    NUMBER_WATER,
    @ApiModelProperty("委外分配-比列分配")
    PROPORTION,
    @ApiModelProperty("委外分配-数量分配")
    QUANTITY,
    @ApiModelProperty("户数均分(切片)")
    NUMBER_AVERAGE_SLICING_ALGORITHM,
    @ApiModelProperty("注水线算法")
    INJECTION_ALGORITHM,
    @ApiModelProperty("户数均分(切片不考虑存量)")
    NUMBER_AVERAGE_SLICE_NO_STOCK,
    @ApiModelProperty("委外-户数均分(切片)")
    NUM_AVG_SLICING_ALGORITHM_OUT,
    @ApiModelProperty("委外-平衡因子均值算法")
    BALANCE_FACTOR_AVG_OUT,

    @ApiModelProperty("人案匹配考虑存量算法")
    CASE_HANDLE,

    @ApiModelProperty("人案匹配不考虑存量算法")
    CASE_HANDLE_NO_STOCK,

}
