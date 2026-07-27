package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: lishuangshuang
 * @Date: 2018-09-27
 * @Description: 费用类别
 */
public enum CostType implements EnumMessage {
//诉讼费用
    @ApiModelProperty("诉讼费用")
    LAWSUIT_COST,
    @ApiModelProperty("公正保函费用")
    FAIR_BACKLETTER_COST,
    @ApiModelProperty("回收金额")
    RECYCLE_MONEY,
    @ApiModelProperty("其他费用")
    OTHER_COST,

}
