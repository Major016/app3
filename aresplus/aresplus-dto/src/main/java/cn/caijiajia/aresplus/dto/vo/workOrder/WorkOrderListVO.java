package cn.caijiajia.aresplus.dto.vo.workOrder;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 工单列表
 *
 * @author shijianpeng
 */
@ApiModel(description = "工单列表")
@Data
public class WorkOrderListVO implements Serializable {
    private static final long serialVersionUID = -1106384530413699154L;
    @ApiModelProperty(value = "工单号")
    private String bpmNo;
    @ApiModelProperty(value = "客户名")
    private String userName;
    @ApiModelProperty(value = "uid")
    private String uid;
    @ApiModelProperty(value = "案件号")
    private String caseNumber;
    @ApiModelProperty(value = "电话号码")
    private String mobile;
    @ApiModelProperty(value = "任务摘要")
    private String taskType;
    @ApiModelProperty(value = "任务摘要")
    private String taskTypeDesc;
    @ApiModelProperty(value = "工单类型")
    private String orderType;
    @ApiModelProperty(value = "工单类型-描述")
    private String orderTypeDesc;
    @ApiModelProperty(value = "特殊工单类型")
    private String specialOrderType;
    @ApiModelProperty(value = "工单状态")
    private String orderStatus;
    @ApiModelProperty(value = "工单状态-描述")
    private String orderStatusDesc;
    @ApiModelProperty(value = "审批状态")
    private String auditStatus;
    @ApiModelProperty(value = "审批结果")
    private String auditStatusDesc;
    @ApiModelProperty(value = "是否加急")
    private Integer isUrgent;
    @ApiModelProperty(value = "是否加急-描述")
    private String isUrgentDesc;
    @ApiModelProperty(value = "是否催办")
    private Integer isUrge;
    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;
    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date handleTime;
    @ApiModelProperty(value = "处理结果")
    private String handleResult;
    @ApiModelProperty(value = "处理人")
    private String handler;
    @ApiModelProperty(value = "审批备注")
    private String auditRemark;
    @ApiModelProperty("是否展示感叹号")
    private boolean isView;
    @ApiModelProperty(value = "处理人id")
    private Long operatorId;
    @ApiModelProperty("是否有工单处理的权限")
    private boolean handleOrder;
    @ApiModelProperty(value = "工单处理上的可连号码")
    private String contactPhone;
    @ApiModelProperty(value = "工单处理上的处理结果")
    private String otherHandleResult;
    /**
     * The Contact relation.
     */
    @ApiModelProperty("与客户关系")
    public String contactRelation;
    /**
     * The Contact relation desc.
     */
    @ApiModelProperty("与客户关系-描述")
    public String contactRelationDesc;
    /**
     * The Contact mobile.
     */
    @ApiModelProperty("可联号码")
    public String contactMobile;
    /**
     * The Contact time.
     */
    @ApiModelProperty("可联时间")
    public Date contactTime;
    /**
     * The Stop mobile.
     */
    @ApiModelProperty("停催号码")
    public String stopMobile;
    /**
     * The Stop type.
     */
    @ApiModelProperty("停催类型")
    public String stopType;
    /**
     * The Stop type desc.
     */
    @ApiModelProperty("停催类型-描述")
    public String stopTypeDesc;
    /**
     * The Stop reason.
     */
    @ApiModelProperty("停催原因")
    public String stopReason;
    /**
     * The Is stop forever.
     */
    @ApiModelProperty("是否永久停催")
    public Integer isStopForever;
    /**
     * The Stop days.
     */
    @ApiModelProperty("停催天数")
    public String stopDays;
    /**
     * The User tag.
     */
    @ApiModelProperty("客户标签")
    public String userTag;
    /**
     * The Problem description.
     */
    @ApiModelProperty("问题描述")
    public String problemDescription;
    @ApiModelProperty(value = "停催号码2")
    private String stopMobile2;
    @ApiModelProperty(value = "停催号码3")
    private String stopMobile3;
    @ApiModelProperty(value = "停催号码4")
    private String stopMobile4;
    @ApiModelProperty(value = "停催号码5")
    private String stopMobile5;
    @ApiModelProperty(value = "操作人所在机构")
    private String deptName;
    @ApiModelProperty(value = "创建人")
    private String createdBy;
    @ApiModelProperty(value = "渠道")
    private String source;
    @ApiModelProperty(value = "渠道-描述")
    private String sourceDesc;
    @ApiModelProperty("经办用户名")
    private String staffId;
    @ApiModelProperty("经办真实姓名")
    private String realName;
    @ApiModelProperty(value = "会话类型")
    private String sessionType;
    @ApiModelProperty(value = "会话时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date sessionTime;
    @ApiModelProperty(value = "联系人姓名")
    private String contactName;
    @ApiModelProperty(value = "电话流水ID")
    private String callId;
    @ApiModelProperty(value = "流水")
    private List<WorkOrderHandleRecordVO> handleHistories;
}
