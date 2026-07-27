package cn.fintecher.fplms.common.bo;

import cn.fintecher.fplms.common.enums.WorkOrderAuditStatus;
import cn.fintecher.fplms.common.enums.WorkOrderType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * QueryWorkOrderHistoryBo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryWorkOrderHistoryBo {
    /**
     * 工单编号
     */
    @ApiModelProperty("工单编号")
    public String bpmNo;
    /**
     * 客户uid
     */
    @ApiModelProperty("客户uid")
    public String uid;

    /**
     * 客户手机号码
     */
    @ApiModelProperty("客户手机号码")
    public String mobile;

    /**
     * 任务摘要
     */
    @ApiModelProperty("任务摘要")
    public String taskType;

    /**
     * 工单类型
     */
    @ApiModelProperty("工单类型")
    public WorkOrderType orderType;

    /**
     * 工单状态
     */
    @ApiModelProperty("工单状态")
    public String orderStatus;

    /**
     * 审批状态
     */
    @ApiModelProperty("审批状态")
    public WorkOrderAuditStatus auditStatus;

    /**
     * 是否加急
     */
    @ApiModelProperty("是否加急")
    public Integer isUrgent;

    /**
     * 工单创建时间
     */
    @ApiModelProperty("工单创建时间")
    public Date createdAt;
    /**
     * 处理时间
     */
    @ApiModelProperty("处理时间")
    public Date handleTime;
    /**
     * 处理结果
     */
    @ApiModelProperty("处理结果")
    public String handleResult;

    /**
     * 处理人
     */
    @ApiModelProperty("处理人")
    public String handler;
    /**
     * 审批结果
     */
    @ApiModelProperty(value = "审批结果")
    private String auditResult;
}
