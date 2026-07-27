package cn.caijiajia.aresplus.dto.resp.workOrder;

import cn.caijiajia.aresplus.dto.enums.WorkOrderAuditStatus;
import cn.caijiajia.aresplus.dto.enums.WorkOrderStopType;
import cn.caijiajia.aresplus.dto.enums.WorkOrderType;
import cn.caijiajia.aresplus.dto.vo.workOrder.CertificateVO;
import cn.caijiajia.aresplus.dto.vo.workOrder.ComplaintDealVO;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import java.util.Date;
import java.util.List;

/**
 * WorkOrderQueryWorkOrderResp
 */
@Data
public class WorkOrderQueryWorkOrderResp {

    @ApiModelProperty(value = "工单号")
    private String bpmNo;

    @ApiModelProperty(value = "客户名")
    private String userName;

    @ApiModelProperty(value = "uid")
    private String uid;

    @ApiModelProperty(value = "案件号")
    private String custNo;

    @ApiModelProperty(value = "案件号")
    private String caseNumber;

    @ApiModelProperty(value = "电话号码")
    private String mobile;

    @ApiModelProperty(value = "任务摘要")
    private String taskType;

    @ApiModelProperty(value = "工单类型")
    private WorkOrderType orderType;

    @ApiModelProperty(value = "工单类型描述")
    private String orderTypeDesc;

    @ApiModelProperty(value = "特殊工单类型")
    private String specialOrderType;

    @ApiModelProperty(value = "工单状态")
    private String orderStatus;

    @ApiModelProperty("工单状态描述")
    private String orderStatusDesc;

    @ApiModelProperty(value = "审批状态")
    private WorkOrderAuditStatus auditStatus;

    @ApiModelProperty("审批状态")
    private String auditStatusDesc;

    @ApiModelProperty(value = "是否加急")
    private Integer isUrgent;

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

    @ApiModelProperty(value = "审批结果")
    private String auditResult;

    @ApiModelProperty(value = "审批备注")
    private String auditRemark;

    @ApiModelProperty("是否展示感叹号")
    private boolean isView;

    @ApiModelProperty("是否有工单处理的权限")
    private boolean handleOrder;
    /**
     * 与客户关系
     */
    @ApiModelProperty("与客户关系")
    public String contactRelation;

    /**
     * 可联号码
     */
    @ApiModelProperty("可联号码")
    public String contactMobile;
    /**
     * 可联时间
     */
    @ApiModelProperty("可联时间")
    public Date contactTime;
    /**
     * 停催号码
     */
    @ApiModelProperty("停催号码")
    public String stopMobile;
    /**
     * 停催类型
     */
    @ApiModelProperty("停催类型")
    public WorkOrderStopType stopType;
    /**
     * 停催原因
     */
    @ApiModelProperty("停催原因")
    public String stopReason;

    /**
     * 是否永久停催
     */
    @ApiModelProperty("是否永久停催")
    public Integer isStopForever;

    /**
     * 停催天数
     */
    @ApiModelProperty("停催天数")
    public String stopDays;

    /**
     * 客户标签
     */
    @ApiModelProperty("客户标签")
    public String userTag;

    /**
     * 问题描述
     */
    @ApiModelProperty("问题描述")
    public String problemDescription;

    /**
     * 停催号码2
     */
    @ApiModelProperty(value = "停催号码2")
    private String stopMobile2;

    /**
     * 停催号码3
     */
    @ApiModelProperty(value = "停催号码3")
    private String stopMobile3;

    /**
     * 停催号码4
     */
    @ApiModelProperty(value = "停催号码4")
    private String stopMobile4;

    /**
     * 停催号码5
     */
    @ApiModelProperty(value = "停催号码5")
    private String stopMobile5;

    @ApiModelProperty(value = "操作人所在机构")
    private String deptName;

    @ApiModelProperty(value = "创建人")
    private String createdBy;

    @ApiModelProperty(value = "渠道")
    private String source;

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
    private List<WorkOrderHandleRecordResp> HandleHistory;

    // 工单内容
    @ApiModelProperty(value = "投诉分类")
    private String complaintCategory;
    @ApiModelProperty(value = "投诉发生时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date complaintTime;
    @ApiModelProperty(value = "渠道分类")
    private String channelCategory;
    @ApiModelProperty(value = "资方来源分类")
    private String assetCategory;
    @ApiModelProperty("凭证")
    private List<CertificateVO> certificates;

    // 工单处理
    @ApiModelProperty(value = "投诉处理")
    private ComplaintDealVO complaintDeal;

    @ApiModelProperty(value = "9号文")
    private Integer involvesDocument9;
}
