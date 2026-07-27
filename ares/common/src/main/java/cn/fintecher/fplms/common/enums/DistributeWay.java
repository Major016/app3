package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * DistributeWay
 * @Author: qijigui
 * @Date: 2018-09-29 18:24
 * @Description:
 */
public enum DistributeWay implements EnumMessage {
//从案件导入到电催
    @ApiModelProperty("从案件导入到电催")
    IMPORT_TO_TEL,

    @ApiModelProperty("从案件导入到外访")
    IMPORT_TO_VISIT,

    @ApiModelProperty("从案件导入到委外访")
    IMPORT_TO_OUTER,

    @ApiModelProperty("从电催到外访")
    IEL_TO_VISIT

}
