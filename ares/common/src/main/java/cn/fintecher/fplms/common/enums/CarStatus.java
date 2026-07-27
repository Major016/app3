package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 车辆情况(正常使用、非本人使用、已典当、已失联、重大事故、外地使用待核实)
 * @Author:chengyuanbo
 * @Desc: 车辆情况(正常使用、非本人使用、已典当、已失联、重大事故、外地使用待核实)
 * @Date:Create in 17:23 2020/3/11
 */
public enum CarStatus implements EnumMessage {
    @ApiModelProperty("正常使用")
    NORMAL_USE,
    @ApiModelProperty("非本人使用")
    NON_PERSONAL_USE,
    @ApiModelProperty("已典当")
    PAWN,
    @ApiModelProperty("已失联")
    LOST_CONTACT,
    @ApiModelProperty("重大事故")
    SERIOUS_ACCIDENT,
    @ApiModelProperty("外地使用待核实")
    WAIT_VERIFIED
}
