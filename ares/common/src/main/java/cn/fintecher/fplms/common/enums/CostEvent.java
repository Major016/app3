package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * CostEvent
 * @Author: lishuangshuang
 * @Date: 2018-09-27
 * @Description: 费用项
 */
public enum CostEvent implements EnumMessage {
//诉讼费
    @ApiModelProperty("诉讼费")
    LAWSUIT_COST,
    @ApiModelProperty("公告费")
    NOTICE_COST,
    @ApiModelProperty("保全费")
    SAVE_COST,

}
