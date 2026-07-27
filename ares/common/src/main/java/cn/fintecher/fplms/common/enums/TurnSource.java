package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;


/**
 * @Author: qijigui
 * @Date: 2018-09-25 10:36
 * @Description: 流转来源
 */
public enum TurnSource implements EnumMessage {
//电催
    @ApiModelProperty("电催")
    TEL,
    @ApiModelProperty("外访")
    VISIT,
    @ApiModelProperty("法务")
    LEGAL,
    @ApiModelProperty("委外")
    OUTER,
    @ApiModelProperty("核销")
    VERIFY,
    @ApiModelProperty("API接口")
    API,
    @ApiModelProperty("Excel导入")
    EXCEL


}
