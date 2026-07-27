package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Auther: xiaqun
 * @Description: 报表类型枚举类
 * @Date: 3:06 下午 2020/12/4
 */
public enum ReportType implements EnumMessage {

    @ApiModelProperty("新增案件明细")
    NEW_CASE_DETAIL,
    @ApiModelProperty("在催案件明细")
    COLLECTING_CASE_DETAIL,
    @ApiModelProperty("案件重组明细")
    RECOMBINE_CASE_DETAIL,
    @ApiModelProperty("标签流水")
    TAG,
    @ApiModelProperty("批注流水")
    CASE_REMARK,
    @ApiModelProperty(value = "案件调整流水")
    TAG_TYPE,
    @ApiModelProperty("催记流水")
    FOLLOW_RECORD,
    @ApiModelProperty("剔除流水")
    ELIMINATE_DETAILED,
    @ApiModelProperty("审批流水")
    APPLY_RECORD,
    @ApiModelProperty("电话流水")
    TEL_RECORD,
    @ApiModelProperty("案件流转明细")
    CASE_TURN_RECORD,
    @ApiModelProperty("短信流水报表")
    MESSAGE_RECORD

    }
