package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * @Auther: xiaqun
 * @Description: 标签实体
 * @Date: 4:52 下午 2020/11/17
 */

@Data
@Entity
@Table(name = "plc_user_tag")
@org.hibernate.annotations.Table(appliesTo = "plc_user_tag",comment = "标签表")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class UserTag implements Serializable {
    private static final long serialVersionUID = -1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ApiModelProperty(value = "主键ID")
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(value = "代码编号")
    @Column(name = "code", columnDefinition = "varchar(10) comment '代码编号'")
    private String code;

    @ApiModelProperty(value = "标签状态")
    @Column(name = "tag_status", columnDefinition = "varchar(20) comment '标签状态：ENABLED表示启用；DISABLED表示停用'")
    @Enumerated(EnumType.STRING)
    private CommonState tagStatus;

    @ApiModelProperty(value = "审批状态")
    @Column(name = "apply_status", columnDefinition = "varchar(10) comment '审批状态：PENDING表示待审批；PASS表示审批通过；REJECT表示审批拒绝'")
    @Enumerated(EnumType.STRING)
    private ApplyStatus applyStatus;

    @ApiModelProperty(value = "标签注记")
    @Column(name = "note", columnDefinition = "varchar(256) comment '标签注记'")
    private String note;

    @ApiModelProperty(value = "优先级")
    @Column(name = "priority", columnDefinition = "int(3) comment '优先级'")
    private Integer priority;

    @ApiModelProperty(value = "描述")
    @Column(name = "description", columnDefinition = "varchar(20) comment '描述'")
    private String description;

    @ApiModelProperty(value = "所属组别")
    @Column(name = "system_group", columnDefinition = "varchar(10) comment '所属组别：SYSTEM表示系统组；MANUAL表示手工组'")
    @Enumerated(EnumType.STRING)
    private SystemGroup systemGroup;

    @ApiModelProperty(value = "标签性质")
    @Column(name = "property", columnDefinition = "varchar(10) comment '标签性质：YES表示是；NO表示否'")
    @Enumerated(EnumType.STRING)
    private CommonFlag property;

    @ApiModelProperty(value = "所属层级")
    @Column(name = "tag_level", columnDefinition = "varchar(10) comment '所属层级：AT表示at；CT表示ct'")
    @Enumerated(EnumType.STRING)
    private TagLevel tagLevel;

    @ApiModelProperty(value = "是否可维护")
    @Column(name = "is_maintain", columnDefinition = "varchar(10) comment '是否可维护：YES表示是；NO表示否'")
    @Enumerated(EnumType.STRING)
    private CommonFlag isMaintain;

    @ApiModelProperty(value = "过期日类型")
    @Column(name = "expire_type", columnDefinition = "varchar(10) comment '过期日类型：FOREVER表示永久；MONTH表示自然月；DATE表示日期'")
    @Enumerated(EnumType.STRING)
    private ExpireType expireType;

    @ApiModelProperty(value = "过期日期")
    @Column(name = "expiration_date", columnDefinition = "datetime comment '过期日期'")
    private Date expirationDate;

    @ApiModelProperty(value = "过期自然月")
    @Column(name = "expiration_month", columnDefinition = "int(5) comment '过期自然月'")
    private Integer expirationMonth;

    @ApiModelProperty(value = "是否是系统标签")
    @Column(name = "is_system", columnDefinition = "varchar(10) comment '是否是系统标签：YES表示是；NO表示否'")
    @Enumerated(EnumType.STRING)
    private CommonFlag isSystem;

    @ApiModelProperty(value = "维护经办人ID")
    @Column(name = "agent_id", columnDefinition = "bigint(20) comment '维护经办人ID'")
    private Long agentId;

    @ApiModelProperty(value = "维护经办人代号")
    @Column(name = "agent_code", columnDefinition = "varchar(100) comment '维护经办人代码'")
    private String agentCode;

    @ApiModelProperty(value = "维护经办人姓名")
    @Column(name = "agent_name", columnDefinition = "varchar(100) comment '维护经办人姓名'")
    private String agentName;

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

    @ApiModelProperty(value = "标签来源")
    @Column(name = "tag_source", columnDefinition = "varchar(10) comment '标签来源'")
    @Enumerated(EnumType.STRING)
    private TagSourceCategory tagSource;

    @ApiModelProperty(value = "特征值是否可见")
    @Column(name = "visible", columnDefinition = "varchar(10) comment '是否可见'")
    private Integer visible;

    @ApiModelProperty(value = "渠道编码")
    @Column(name = "tenant_code", columnDefinition = "varchar(50) comment '渠道编码'")
    private String tenantCode;
}
