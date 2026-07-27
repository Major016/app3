package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @Author: qijigui
 * @Date: 2018-10-10 20:13
 * @Description:
 */
@Data
public class CaseApplyRecordResponse {

    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("申请号")
    private String applyNo;

    @ApiModelProperty("bpm单号")
    private String bpmNo;

    @ApiModelProperty("批次号")
    private String  batchNumber;

    @ApiModelProperty("案件Id")
    private Long caseId;

    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty("客户姓名")
    private String personalName;

    @ApiModelProperty("申请类型")
    private ApplyCategory applyCategory;

    @ApiModelProperty(value = "申请人ID")
    private Long applyUserId;

    @ApiModelProperty("申请人姓名")
    private String applyRealName;

    @ApiModelProperty("申请人部门名称")
    private String applyUserDeptName;

    @ApiModelProperty("申请人动态部门名称（可能记录的是一级或二级或三级部门名称）")
    private String applyUserDynamicDeptName;

    @ApiModelProperty(value = "维护经办人代号")
    private String agentCode;

    @ApiModelProperty("渠道")
    private RuleCategory channelType;

    @ApiModelProperty("申请时间")
    private Date applyTime;

    @ApiModelProperty("审核状态")
    private ApplyStatus applyStatus;

    @ApiModelProperty("审核时间")
    private Date checkTime;

    @ApiModelProperty("调整金额")
    private BigDecimal adjustmentAmount;

    @ApiModelProperty("调整原因")
    private String adjustmentCause;

    @ApiModelProperty("申请说明")
    private String applyDescription;

    @ApiModelProperty("附件Ids")
    private String fileIds;

    @ApiModelProperty("附件信息")
    private List<FileInfo> fileInfoList;

    @ApiModelProperty("审批的来源ID")
    private Long caseTaskId;

    @ApiModelProperty("显示关联ID")
    private String relationId;
    @ApiModelProperty("审批到达时间")
    private Date updatedAt;
    @Data
    public class FileInfo {
        private String fileId;
        private String url;
        private String fileName;
    }

    @ApiModelProperty("审核人姓名")
    private String checkUserRealNameLinked;

    @ApiModelProperty(value = "停催到期时间")
    private Date pauseDueTime;

    @ApiModelProperty("减免金额")
    private BigDecimal derateAmount;

    @ApiModelProperty(value = "流转去向")
    @NotNull(message = "{caseApplyRecord.turnGoal.is.required}")
    private TurnGoal turnGoal;

    @ApiModelProperty("协催结束时间")
    private Date visitEndDate;

    @ApiModelProperty("协催类型")
    @Enumerated(EnumType.STRING)
    private AssistType assistType;

    @ApiModelProperty("扣划类型")
    private RepaymentType repaymentType;

    @ApiModelProperty("扣划期数")
    private Integer repaymentPeriods;

    @ApiModelProperty("还款金额")
    private BigDecimal repayAmount;

    @ApiModelProperty(value = "停催类型")
    private CaseHaltCategory caseHaltCategory;

    @ApiModelProperty(value = "留案操作日期")
    private Date leaveDate;

    @ApiModelProperty(value = "留案到期日期")
    private Date leaveDueDate;

    @ApiModelProperty(value = "审核人id")
    private List<String> checkUserLinkedList;

    @ApiModelProperty(value = "审核人")
    private String checkUserLinked;

    @ApiModelProperty(value = "备注")
    private String remark;
    @ApiModelProperty(value = "当前步数")
    private Integer step;
    @ApiModelProperty(value = "是否可以审批")
    private boolean canApprove;

}
