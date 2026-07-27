package cn.caijiajia.themis.dto.vo.workOrder;

import cn.caijiajia.aresplus.dto.vo.workOrder.ComplaintDealVO;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 工单详情
 *
 * @author shijianpeng
 */
@ApiModel(description = "工单详情")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WorkOrderDetailVO implements Serializable {
    private static final long serialVersionUID = -8050058043072118168L;
    @ApiModelProperty(value = "工单编号")
    private String bpmNo;
    @ApiModelProperty(value = "uid")
    private String uid;
    @ApiModelProperty(value = "客户姓名")
    private String userName;
    @ApiModelProperty(value = "客户号")
    private String caseNumber;
    @ApiModelProperty(value = "手机号码")
    private String mobile;
    @ApiModelProperty(value = "联系人姓名")
    private String contactName;
    @ApiModelProperty(value = "任务摘要")
    private String taskType;
    @ApiModelProperty(value = "任务摘要-描述")
    private String taskTypeDesc;
    @ApiModelProperty("与客户关系")
    public String contactRelation;
    @ApiModelProperty("与客户关系-描述")
    public String contactRelationDesc;
    @ApiModelProperty("可联号码")
    public String contactMobile;
    @ApiModelProperty("可联时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    public Date contactTime;
    @ApiModelProperty(value = "是否加急")
    private Integer isUrgent;
    @ApiModelProperty(value = "是否加急-描述")
    private String isUrgentDesc;
    @ApiModelProperty("客户标签")
    public String userTag;
    @ApiModelProperty(value = "工单状态")
    private String orderStatus;
    @ApiModelProperty(value = "工单状态-描述")
    private String orderStatusDesc;
    @ApiModelProperty(value = "审批状态")
    private String auditStatus;
    @ApiModelProperty(value = "审批结果")
    private String auditStatusDesc;
    @ApiModelProperty("问题描述")
    public String problemDescription;
    @ApiModelProperty("凭证")
    public List<CertificateVO> certificates;
    @ApiModelProperty(value = "工单类型")
    private String orderType;
    @ApiModelProperty(value = "工单类型")
    private String orderTypeDesc;
    @ApiModelProperty(value = "处理人")
    private String handler;
    @ApiModelProperty("工单创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    // 工单内容
    @ApiModelProperty(value = "投诉分类")
    private String complaintCategory;    @ApiModelProperty(value = "投诉发生时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date complaintTime;
    @ApiModelProperty(value = "渠道分类")
    private String channelCategory;
    @ApiModelProperty(value = "资方来源分类")
    private String assetCategory;

    // 工单处理
    @ApiModelProperty(value = "投诉处理")
    private ComplaintDealVO complaintDeal;

    // 其他
    @ApiModelProperty(value = "特殊工单类型")
    private String specialOrderType;
    @ApiModelProperty("创建时间")
    private Date handleTime;
    @ApiModelProperty(value = "处理结果")
    private String handleResult;
    @ApiModelProperty("工单处理中的可联号码")
    private String contactPhone;
    @ApiModelProperty(value = "审批备注")
    private String auditRemark;
    @ApiModelProperty("停催号码")
    private String stopMobile;
    @ApiModelProperty("停催类型")
    private String stopType;
    @ApiModelProperty("停催原因")
    private String stopReason;
    @ApiModelProperty("是否永久停催")
    private Integer isStopForever;
    @ApiModelProperty("停催天数")
    private String stopDays;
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
    @ApiModelProperty(value = "电话流水ID")
    private String callId;
    @ApiModelProperty("是否涉及9类文件")
    private Integer involvesDocument9;
    /**
     * 凭证
     */
    @Data
    public static class CertificateVO implements Serializable {
        private static final long serialVersionUID = 2361849279147662059L;
        @ApiModelProperty(value = "base64转码后的附件")
        private String base64;
        @ApiModelProperty(value = "附件类型")
        private String minetype;
        @ApiModelProperty(value = "凭证文件名")
        private String name;
    }
}
