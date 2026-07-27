package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * CasePoolType
 * @program: fplms-server
 * @description: 案件池类型
 * @author: fan.cheng
 * @create: 2019/12/3 9:48
 */
public enum CasePoolType implements EnumMessage {
    //待分配案件池、电催待分配、电催催收中、电催回收案件池、外访待分配、外访催收中、外访回收案件池、法务待分配、法务催收中、法务回收案件池。
    @ApiModelProperty(value = "待分配案件池")
    WAIT_DISTRIBUTION,
    @ApiModelProperty(value = "回收案件池")
    RECOVERED_DISTRIBUTION,
    @ApiModelProperty(value = "电催待分配案件池")
    TEL_WAIT_DISTRIBUTION,
    @ApiModelProperty(value = "电催催收中案件池")
    TEL_COLLECTING,
    @ApiModelProperty(value = "电催回收案件池")
    TEL_RETURN,
    @ApiModelProperty(value = "外访待分配案件池")
    VISIT_WAIT_DISTRIBUTION,
    @ApiModelProperty(value = "外访催收中案件池")
    VISIT_COLLECTING,
    @ApiModelProperty(value = "外访回收案件池")
    VISIT_RETURN,
    @ApiModelProperty(value = "法务待分配案件池")
    LEGAL_WAIT_DISTRIBUTION,
    @ApiModelProperty(value = "法务催收中案件池")
    LEGAL_COLLECTING,
    @ApiModelProperty(value = "法务回收案件池")
    LEGAL_RETURN,
//    @ApiModelProperty(value = "委外待分配案件池")
//    OUTER_WAIT_DISTRIBUTION,
//    @ApiModelProperty(value = "委外回收案件池")
//    OUTER_RETURN

}
