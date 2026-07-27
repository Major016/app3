package cn.fintecher.fplms.common.enums;


import io.swagger.annotations.ApiModelProperty;

/**
 * 客户、订单、联络信息、出催、分案结果
 * @author
 */
public enum BatchDayEnum implements EnumMessage {
    //客户
    @ApiModelProperty(value = "CUSTOMER_INFO_JOB")
    CUSTOMER_INFO_JOB,
    //订单
    @ApiModelProperty(value = "ORDER_INFO_JOB")
    ORDER_INFO_JOB,
    //联络信息
    @ApiModelProperty(value = "CONTACT_INFO_JOB")
    CONTACT_INFO_JOB,
    //出催
    @ApiModelProperty(value = "OUT_COLLECTION_JOB")
    OUT_COLLECTION_JOB,
    //分案结果
    @ApiModelProperty(value = "CASE_DECISION_RESULT_JOB")
    CASE_DECISION_RESULT_JOB,
    //数仓所有中间表数据写入完成
    @ApiModelProperty(value = "DONE")
    SWITCH_MID_IMPORT_END,
    //催收导入完成
    @ApiModelProperty(value = "1")
    SWITCH_IMPORT_END,
}
