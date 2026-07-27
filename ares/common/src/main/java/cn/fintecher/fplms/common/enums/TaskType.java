package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: jian.li
 * @Description: 任务类型
 * @Date 2018/11/27
 */
public enum TaskType implements EnumMessage {
//案件导入
    @ApiModelProperty(value = "案件导入")
    CASE_IMPORT,
    @ApiModelProperty(value = "案件确认")
    CASE_CONFIRM,
    @ApiModelProperty(value = "策略分案")
    CASE_STRATEGY,
    @ApiModelProperty(value = "晚间批量")
    OVERNIGHT_JOB,
    @ApiModelProperty(value = "催收队列")
    LABELING_STRATEGY,
    @ApiModelProperty(value = "Excel导入")
    EXCEL_IMPORT,
	@ApiModelProperty(value = "案件更新")
    OVERDUE_CASE_UPDATE_JOB,
    @ApiModelProperty(value = "案件金额更新")
    OVERDUE_AMOUNT_UPDATE_JOB,
    @ApiModelProperty(value = "案件附件批量上传")
    CASE_FILE_UPLOAD,
    @ApiModelProperty(value = "标签流水导出")
    TAG_REPORT_EXPORT,
    @ApiModelProperty(value = "批注流水导出")
    CASE_REMARK_REPORT_EXPORT,
    @ApiModelProperty(value = "案件调整类型流水导出")
    TAG_TYPE_REPORT_EXPORT,
    @ApiModelProperty(value = "催记流水导出")
    FOLLOWUP_RECORD_REPORT_EXPORT,
    @ApiModelProperty(value = "剔除流水导出")
    ELIMINATE_DETAILED_REPORT_EXPORT,
    @ApiModelProperty("新增案件明细导出")
    NEW_CASE_DETAIL_EXPORT,
    @ApiModelProperty("在催案件明细导出")
    COLLECTING_CASE_DETAIL_EXPORT,
    @ApiModelProperty("案件重组明细导出")
    RECOMBINE_CASE_DETAIL_EXPORT,
    @ApiModelProperty("审批流水明细导出")
    APPLY_RECORD_EXPORT,
    @ApiModelProperty("电话流水明细导出")
    CALL_CENTER_RECORD_EXPORT,
    @ApiModelProperty("案件流转明细")
    TURN_RECORD_EXPORT,
    @ApiModelProperty("短信流水导出")
    MESSAGE_RECORD_EXPORT,
    @ApiModelProperty("生产")
    PRODUCTION,
    @ApiModelProperty("试跑")
    TRY_TO_RUN,
    @ApiModelProperty("规则码分案")
    RULE_CODE_DISTRIBUTE

}
