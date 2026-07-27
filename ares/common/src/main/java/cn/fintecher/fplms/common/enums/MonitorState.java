package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author Created by ChenChang on 2018/7/2.
 */
public enum MonitorState implements EnumMessage {
    @ApiModelProperty("分案结果导入任务")
    CASE_RESULT_INFO_JOB,
    @ApiModelProperty("催收客户联系人导入任务")
    PERSONAL_CONTACT_INFO_JOB,
    @ApiModelProperty("日切任务")
    DAY_CLEAR_JOB,
    @ApiModelProperty("催收案件导入任务")
    CASE_INFO_JOB,
    @ApiModelProperty("催收订单信息导入任务")
    LONE_INFO_JOB,
    @ApiModelProperty("出催信息导入任务")
    OUT_COLLECTION_JOB

}
