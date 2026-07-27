package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.WorkOrderAuditStatus;
import cn.fintecher.fplms.common.enums.WorkOrderStopType;
import cn.fintecher.fplms.common.enums.WorkOrderType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @Author: gufeng
 * @Description: 工单
 * @Date 2022/03/01
 */
@Entity
@Table(name = "plc_work_order")
@org.hibernate.annotations.Table(appliesTo = "plc_work_order",comment = "客服工单表")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlcWorkOrder implements Serializable {

    private static final long serialVersionUID = -3536230182688543368L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id",columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;

    @ApiModelProperty(value = "工单号")
    private String bpmNo;

    @ApiModelProperty(value = "uid")
    private String uid;

    @ApiModelProperty(value = "姓名")
    private String name;

    @ApiModelProperty(value = "custNo")
    private String custNo;

    @ApiModelProperty(value = "电话号码")
    private String mobile;

    @ApiModelProperty(value = "任务摘要")
    private String taskType;

    @ApiModelProperty(value = "工单类型")
    @Enumerated(EnumType.STRING)
    private WorkOrderType orderType;

    @ApiModelProperty(value = "可联时间")
    private Date contactTime;

    @ApiModelProperty(value = "可联号码")
    private String contactMobile;

    @ApiModelProperty(value = "联系人关系")
    private String contactRelation;

    @ApiModelProperty(value = "是否加急 1=是 0=否")
    private Integer isUrgent;

    @ApiModelProperty(value = "停催号码")
    private String stopMobile;

    @ApiModelProperty(value = "停催原因")
    private String stopReason;

    @ApiModelProperty(value = "是否永久停催 1=是 0=否")
    private Integer isStopForever;

    @ApiModelProperty(value = "停催天数")
    private String stopDays;

    @ApiModelProperty(value = "停催类型")
    @Enumerated(EnumType.STRING)
    private WorkOrderStopType stopType;

    @ApiModelProperty(value = "工单状态 0:待分配 1:待处理,2:处理中,3:已过期,4:已完成,5:已踢退")
    private Integer orderStatus;

    @ApiModelProperty(value = "审批状态")
    @Enumerated(EnumType.STRING)
    private WorkOrderAuditStatus auditStatus;

    @ApiModelProperty(value = "处理人")
    private Long operatorId;

    @ApiModelProperty(value = "工单小组类别")
    private String groupType;

    @ApiModelProperty(value = "审批人")
    private Long auditId;

    @ApiModelProperty(value = "问题描述")
    private String problemDescription;

    @ApiModelProperty(value = "客户标签")
    private String label;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

    @ApiModelProperty(value = "创建人")
    private String createdBy;

    @ApiModelProperty(value = "更新人")
    private Long updatedBy;

    @ApiModelProperty(value = "停催号码2")
    private String stopMobile2;

    @ApiModelProperty(value = "停催号码3")
    private String stopMobile3;

    @ApiModelProperty(value = "停催号码4")
    private String stopMobile4;

    @ApiModelProperty(value = "停催号码5")
    private String stopMobile5;

    @ApiModelProperty(value = "发起渠道")
    private String source;

    @ApiModelProperty("下次提醒时间")
    private Date reminderTime;

    @ApiModelProperty("经办用户名")
    private String staffId;

    @ApiModelProperty("会话类型")
    private String sessionType;

    @ApiModelProperty("电话流水ID")
    private String callId;


}
