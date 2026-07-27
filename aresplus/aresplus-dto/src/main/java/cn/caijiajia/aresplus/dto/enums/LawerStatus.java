package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: lishuangshuang
 * @Date: 2018-09-28
 * @Description: 诉讼跟进步骤
 */
public enum LawerStatus implements EnumMessage {
//立案
    @ApiModelProperty("立案")
    COURT,
    @ApiModelProperty("庭审")
    CHECK,
    @ApiModelProperty("执行立案")
    COURT_EXECUTE,
    @ApiModelProperty("案件执行中")
    EXECUTION,
    @ApiModelProperty("结案")
    CLOSING_CASE,
    @ApiModelProperty("执行终结")
    END,
    @ApiModelProperty("撤诉")
    WITHDRAWAL_PROSECUTION,
    @ApiModelProperty("参与分配")
    TAKE

}
