package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.CommonState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.Set;

/**
 * @Auther: xiaqun
 * @Description: 案件类型实体
 * @Date: 9:28 上午 2020/11/20
 */

@Data
@Entity
@Table(name = "plc_case_adjust_type")
@org.hibernate.annotations.Table(appliesTo = "plc_case_adjust_type",comment = "案件类型表")
public class CaseAdjustType implements Serializable {
    private static final long serialVersionUID = -1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ApiModelProperty(value = "主键ID")
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(value = "类型名称")
    @Column(name = "name", columnDefinition = "varchar(50) comment '类型名称'")
    private String name;

    @ApiModelProperty(value = "状态:ENABLED,启用;DISABLED:停用")
    @Column(name = "status", columnDefinition = "varchar(20) comment '状态:ENABLED,启用;DISABLED:停用'")
    @Enumerated(EnumType.STRING)
    private CommonState status;

    @ApiModelProperty(value = "审核状态")
    @Column(name = "applyStatus", columnDefinition = "varchar(20) comment '审核状态'")
    @Enumerated(EnumType.STRING)
    private ApplyStatus applyStatus;

    @ApiModelProperty(value = "注记")
    @Column(name = "note", columnDefinition = "varchar(200) comment '注记'")
    private String note;

    @ApiModelProperty(value = "客户标签集合")
    @ManyToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinTable(name = "plc_type_tag", joinColumns = @JoinColumn(name = "type_id"), inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<UserTag> userTags;

    @ApiModelProperty(value = "释放的标签集合")
    @ManyToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinTable(name = "plc_type_tag_del", joinColumns = @JoinColumn(name = "type_id"), inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<UserTag> delTags;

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

    @ApiModelProperty(value = "渠道编码")
    @Column(name = "tenant_code", columnDefinition = "varchar(50) comment '渠道编码'")
    private String tenantCode;
}
