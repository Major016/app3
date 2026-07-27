package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "plc_stop_collection")
@org.hibernate.annotations.Table(appliesTo = "plc_stop_collection", comment = "停催管理表")
public class StopCollection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("客户号")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "case_number", columnDefinition = "varchar(100) comment '客户号'",referencedColumnName = "case_number")
    private CaseInfo caseInfo;

    @ApiModelProperty(value = "联系人id")
    @Column(columnDefinition = "bigint(20) COMMENT '联系人id'")
    private Long contId;

    @ApiModelProperty(value = "联系人姓名")
    @Column(columnDefinition = "varchar(128) COMMENT '联系人姓名'")
    private String contName;

    @ApiModelProperty(value = "联系人值")
    @Column(columnDefinition = "varchar(128) COMMENT '联系人值'")
    private String contValue;

    @ApiModelProperty(value = "停催类型")
    @Column(columnDefinition = "varchar(32) COMMENT '停催类型 CASE=案件停催 PHONE=电话号码停催 SMS=短信停催'")
    private String stopType;

    @ApiModelProperty(value = "停催状态")
    @Column(columnDefinition = "varchar(32) COMMENT '停催状态:STOP_APPROVING=停催审批中 STOPPING=停催中 REMOVE_APPROVING=停催解除审批中 REMOVED=已解除停催'")
    private String stopStatus;

    @ApiModelProperty(value = "停催开始日")
    @Column(columnDefinition = "date COMMENT '停催开始日'")
    private Date stopStartTime;

    @ApiModelProperty(value = "停催到期日")
    @Column(columnDefinition = "date COMMENT '停催到期日'")
    private Date stopEndDate;

    @ApiModelProperty(value = "停催申请人用户名")
    @Column(columnDefinition = "varchar(128) COMMENT '停催申请人用户名'")
    private String applyUserName;

    @ApiModelProperty(value = "停催申请人姓名")
    @Column(columnDefinition = "varchar(32) COMMENT '停催申请人姓名'")
    private String applyRealName;

    @ApiModelProperty(value = "停催申请来源系统名")
    @Column(columnDefinition = "varchar(64) COMMENT '停催申请来源系统名'")
    private String applyFromSystem;

    @ApiModelProperty(value = "停催原因")
    @Column(columnDefinition = "varchar(256) COMMENT '停催原因'")
    private String stopReason;

    @ApiModelProperty(value = "停催备注")
    @Column(columnDefinition = "varchar(256) COMMENT '停催备注'")
    private String stopRemark;

    @ApiModelProperty(value = "解除停催状态")
    @Column(columnDefinition = "解除停催状态\\nNOT_APPLY未申请\\nPENDING待审批\\nPASS审批通过\\nREJECT审批拒绝\\nOVERDUE 已过期")
    private String removeApplyStatus;

    @ApiModelProperty(value = "停催解除时间")
    @Column(columnDefinition = "date COMMENT '停催解除时间'")
    private Date removeTime;

    @ApiModelProperty(value = "停催解除操作人用户名")
    @Column(columnDefinition = "varchar(128) COMMENT '停催解除操作人用户名'")
    private String removeUserName;

    @ApiModelProperty(value = "停催解除操作人姓名")
    @Column(columnDefinition = "varchar(32) COMMENT '停催解除操作人姓名'")
    private String removeRealName;

    @ApiModelProperty(value = "停催解除来源系统")
    @Column(columnDefinition = "varchar(64) COMMENT '停催解除来源系统'")
    private String removeFromSystem;

    @ApiModelProperty(value = "停催解除原因")
    @Column(columnDefinition = "varchar(256) COMMENT '停催解除原因'")
    private String removeReason;

    @ApiModelProperty(value = "停催解除备注")
    @Column(columnDefinition = "varchar(256) COMMENT '停催解除备注'")
    private String removeRemark;

    @ApiModelProperty(value = "创建时间")
    @Column(columnDefinition = "datetime COMMENT '创建时间'")
    private Date createdAt;

    @ApiModelProperty(value = "更新时间")
    @Column(columnDefinition = "datetime COMMENT '更新时间'")
    private Date updatedAt;

}
