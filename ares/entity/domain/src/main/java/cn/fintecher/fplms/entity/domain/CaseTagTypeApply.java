package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.ApplyType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Auther: xiaqun
 * @Description: 案件类型调整申请实体
 * @Date: 10:12 上午 2020/11/21
 */

@Data
@Entity
@Table(name = "plc_case_tag_type_apply")
@org.hibernate.annotations.Table(appliesTo = "plc_case_tag_type_apply",comment = "案件类型调整申请表")
public class CaseTagTypeApply {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ApiModelProperty(value = "主键ID")
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("申请号")
    @Column(nullable = false,columnDefinition = "varchar(100) comment '申请号'")
    private String applyNo;

    @ApiModelProperty(value = "账户号")
    @Column(name = "case_number", columnDefinition = "varchar(100) COMMENT '账户号'")
    private String caseNumber;

    @ApiModelProperty(value = "客户ID")
    @Column(name = "personal_id", nullable = false, columnDefinition = "varchar(100) comment '客户ID'")
    private String personalId;

    @ApiModelProperty(value = "客户名称")
    @Column(name = "customer_name", columnDefinition = "varchar(350) COMMENT '客户名称'")
    private String customerName;

    @ApiModelProperty(value = "手机号")
    @Column(name = "phone_no", columnDefinition = "varchar(20) comment '手机号'")
    private String phoneNo;

    @ApiModelProperty(value = "身份证号")
    @Column(name = "id_card", columnDefinition = "varchar(20) comment '身份证号'")
    private String idCard;

    @ApiModelProperty(value = "案件类型ID")
    @Column(name = "type_id", nullable = false, columnDefinition = "bigint(20) comment '案件类型ID'")
    private Long typeId;

    @ApiModelProperty(value = "案件类型名称")
    @Column(name = "type_name", columnDefinition = "varchar(100) COMMENT '案件类型名称'")
    private String typeName;

    @ApiModelProperty(value = "调整注记")
    @Column(name = "note", columnDefinition = "varchar(200) COMMENT '调整注记'")
    private String note;

    @ApiModelProperty(value = "审批状态")
    @Column(name = "apply_status", columnDefinition = "varchar(10) comment '审批状态：PENDING表示待审批；PASS表示审批通过；REJECT表示审批拒绝'")
    @Enumerated(EnumType.STRING)
    private ApplyStatus applyStatus;

    @ApiModelProperty(value = "维护经办人ID")
    @Column(name = "agent_id", columnDefinition = "bigint(20) comment '维护经办人ID'")
    private Long agentId;

    @ApiModelProperty(value = "维护经办人代号")
    @Column(name = "agent_code", columnDefinition = "varchar(100) comment '维护经办人代码'")
    private String agentCode;

    @ApiModelProperty(value = "维护经办人姓名")
    @Column(name = "agent_name", columnDefinition = "varchar(100) comment '维护经办人姓名'")
    private String agentName;

    @ApiModelProperty(value = "申请人部门ID")
    @Column(name = "department_id", columnDefinition = "bigint(20) comment '申请人部门ID'")
    private Long departmentId;

    @ApiModelProperty(value = "申请部门代码")
    @Column(name = "department_no", columnDefinition = "varchar(100) comment '申请部门代码'")
    private String departmentNo;

    @ApiModelProperty(value = "申请部门名称")
    @Column(name = "department_name", columnDefinition = "varchar(100) comment '申请部门名称'")
    private String departmentName;

    @ApiModelProperty(value = "维护时间")
    @Column(name = "maintain_date", columnDefinition = "datetime comment '维护时间'")
    private Date maintainDate;

    @ApiModelProperty(value = "复核人ID")
    @Column(name = "reviewer_id", columnDefinition = "bigint(20) comment '复核人ID'")
    private Long reviewerId;

    @ApiModelProperty(value = "复核人代号")
    @Column(name = "reviewer_code", columnDefinition = "varchar(100) comment '复核人代号'")
    private String reviewerCode;

    @ApiModelProperty(value = "复核人姓名")
    @Column(name = "reviewer_name", columnDefinition = "varchar(100) comment '复核人姓名'")
    private String reviewerName;

    @ApiModelProperty(value = "复核时间")
    @Column(name = "reviewer_date", columnDefinition = "datetime comment '复核时间'")
    private Date reviewerDate;

    @ApiModelProperty(value = "创建时间")
    @Column(name = "created_at", columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty(value = "修改时间")
    @Column(name = "updated_at", columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

    @ApiModelProperty(value = "渠道编码")
    @Column(name = "tenant_code", columnDefinition = "varchar(50) comment '渠道编码'")
    private String tenantCode;
}
