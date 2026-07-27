package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * DistributeType
 * @Author: qijigui
 * @Date: 2018-09-11 16:15
 * @Description: 案件管理 中的分配類型
 */
public enum DistributeType implements EnumMessage {
    @ApiModelProperty("电催")
    TEL,
//    @ApiModelProperty("委外")
//    OUTER,
    @ApiModelProperty("外访")
    VISIT,
    @ApiModelProperty("法务")
    LEGAL,

}
