package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.RuleCategory;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @author 项目名称：fplms-server
 * 类 名 称：CaseInfoRecord
 * 创建时间：2020/2/24 18:40
 * 创 建 人：cowwa
 * 类 描 述：
 */
@Data
@Entity
@Table(name = "plc_case_info_record")
@NamedEntityGraph(name = "CaseInfoRecord.Graph", attributeNodes = {@NamedAttributeNode(value = "caseInfo")})
@org.hibernate.annotations.Table(appliesTo = "plc_case_info_record", comment = "分案表")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CaseInfoRecord implements Serializable {
    private static final long serialVersionUID = -1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("客户号")
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "case_number", columnDefinition = "varchar(100) comment '客户号'",referencedColumnName = "case_number")
    private CaseInfo caseInfo;

    @ApiModelProperty("ptp电话码")
    @Column(name = "ptp_code", columnDefinition = "varchar(10) DEFAULT 'normal' comment 'ptp电话码'")
    private String ptpCode;

    @ApiModelProperty(value = "ptp修改时间")
    @Column(name="ptp_updated_at",columnDefinition = "datetime comment 'ptp修改时间'")
    private Date ptpUpdatedAt;

    @ApiModelProperty("普通催收员ID")
    @Column(columnDefinition = "bigint(20) comment '普通催收员ID'")
    private Long currentCollectorId;

    @ApiModelProperty("普通催收员")
    @Column(columnDefinition = "varchar(100) comment '普通催收员真实姓名'")
    private String currentCollectorRealName;

    @ApiModelProperty("普通催收员code")
    @Column(columnDefinition = "varchar(100) comment '普通催收员code'")
    private String currentCollectorCode;

    @ApiModelProperty("普通催收员所属机构Id")
    @Column(name = "current_dept_id", columnDefinition = "bigint(20) comment '普通催收员所属机构Id'")
    private Long deptId;

    @ApiModelProperty("普通催收员所属机构code")
    @Column(name = "dept_code", columnDefinition = "varchar(100) comment '普通催收员所属机构code'")
    private String deptCode;

    @ApiModelProperty("普通催收员所属机构名称")
    @Column(columnDefinition = "varchar(200) comment '普通催收员所属机构名称'")
    private String deptName;

    @ApiModelProperty(value = "留案到期日期（指定锁定时间）")
    @Column(name="case_expire_date",columnDefinition = "datetime comment '（指定锁定时间）'")
    private Date caseExpireDate;

    @ApiModelProperty(value = "协催到期日")
    @Column(name="assist_case_expire_date",columnDefinition = "datetime comment '协催到期日'")
    private Date assistCaseExpireDate;

    @ApiModelProperty("协催人员ID")
    @Column(columnDefinition = "bigint(20) comment '协催人员ID'")
    private Long assistCollectorId;

    @ApiModelProperty("协催人员真实姓名")
    @Column(columnDefinition = "varchar(100) comment '协催人员真实姓名'")
    private String assistCollectorRealName;

    @ApiModelProperty(value = "协催机构Id")
    @Column(columnDefinition = "bigint comment '协催机构Id'")
    private Long assistDeptId;

    @ApiModelProperty(value = "协催机构Code")
    @Column(columnDefinition = "varchar(100) comment '协催机构Code'")
    private String assistDeptCode;

    @ApiModelProperty(value = "协催机构名称")
    @Column(columnDefinition = "varchar(100) comment '协催机构名称'")
    private String assistDeptName;

    @ApiModelProperty("分案时间")
    @Column(columnDefinition = "datetime comment '分案时间'")
    private Date distributeTime;

    @ApiModelProperty(value = "规则码code")
    @Column(columnDefinition = "varchar(50) comment '规则码code'")
    private String ruleCode;

    @ApiModelProperty(notes = "催收方式")
    @Column(columnDefinition = "varchar(32) comment '催收方式: '")
    @Enumerated(EnumType.STRING)
    private RuleCategory ruleCategory;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

    @ApiModelProperty("操作人姓名")
    @Column(columnDefinition = "varchar(30) comment '操作人姓名'")
    private String operatorRealName;

    @ApiModelProperty("操作人ID")
    @Column(columnDefinition = "bigint(20) comment '操作人ID'")
    private Long operatorId;

    @ApiModelProperty("批次号")
    @Column(nullable = false,columnDefinition = "varchar(100) comment '批次号'")
    private String batchNo;

    @ApiModelProperty("订单笔数")
    @Column(columnDefinition = "int(20) comment '订单笔数'")
    private Integer orderCount;

    @ApiModelProperty("批次手别")
    @Column(columnDefinition = "varchar(64) comment '批次手别'")
    private String handLevel;

    @ApiModelProperty(value = "手工标识")
    @Column(columnDefinition = "text comment '手工标识'")
    private String handworkCode;

    @ApiModelProperty("上次进线时间")
    @Column(columnDefinition = "datetime comment '上次进线时间'")
    private Date lastInboundTime;

    @ApiModelProperty(value = "租户标识")
    @Column(columnDefinition = "varchar(50) comment '租户标识'")
    private String tenantCode;


    @ApiModelProperty(value = "分配来源")
    @Column(columnDefinition = "varchar(64) comment '分配来源'")
    private String source;
}
