package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: qijigui
 * @Date: 2018-09-28 17:51
 * @Description:
 */
public enum CommissionStrategyType implements EnumMessage {
//按照户数
    @ApiModelProperty("按照户数")
    NUMBER,
    @ApiModelProperty("按回收率")
    RETURN_RATE

}
