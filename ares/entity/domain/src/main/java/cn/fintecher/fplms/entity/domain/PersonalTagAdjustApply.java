package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.CommonFlag;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Auther: xiaqun
 * @Description: 客户标签调整申请实体
 * @Date: 4:15 下午 2020/11/21
 */
@Data
@Entity
@Table(name = "plc_personal_tag_adjust_apply")
@org.hibernate.annotations.Table(appliesTo = "plc_personal_tag_adjust_apply",comment = "客户层标签调整表")
public class PersonalTagAdjustApply {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ApiModelProperty(value = "主键ID")
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(value = "客户ID")
    @Column(name = "personal_id", columnDefinition = "varchar(100) COMMENT '客户ID'")
    private String personalId;

    @ApiModelProperty(value = "客户姓名")
    @Column(name = "personal_name", columnDefinition = "varchar(100) COMMENT '客户姓名'")
    private String personalName;

    @ApiModelProperty(value = "手机号")
    @Column(name = "phone_no", columnDefinition = "varchar(20) COMMENT '手机号'")
    private String phoneNo;

    @ApiModelProperty(value = "身份证号")
    @Column(name = "id_card", columnDefinition = "varchar(20) comment '身份证号'")
    private String idCard;

    @ApiModelProperty(value = "新增标签ID集合")
    @Column(name = "add_tag_ids", columnDefinition = "varchar(1000) COMMENT '新增标签ID集合'")
    private String addTagIds;

    @ApiModelProperty(value = "新增标签名称集合")
    @Column(name = "add_tag_names", columnDefinition = "varchar(500) COMMENT '新增标签名称集合'")
    private String addTagNames;

    @ApiModelProperty(value = "释放标签ID集合")
    @Column(name = "del_tag_ids", columnDefinition = "varchar(1000) COMMENT '释放标签ID集合'")
    private String delTagIds;

    @ApiModelProperty(value = "释放标签名称集合")
    @Column(name = "del_tag_names", columnDefinition = "varchar(500) COMMENT '释放标签名称集合'")
    private String delTagNames;

    @ApiModelProperty(value = "调整注记")
    @Column(name = "note", columnDefinition = "varchar(200) COMMENT '调整注记'")
    private String note;

    @ApiModelProperty(value = "审批状态")
    @Column(name = "apply_status", columnDefinition = "varchar(10) comment '审批状态：PENDING表示待审批；PASS表示审批通过；REJECT表示审批拒绝'")
    @Enumerated(EnumType.STRING)
    private ApplyStatus applyStatus;

    @ApiModelProperty(value = "是否批量上传")
    @Column(name = "is_upload", columnDefinition = "varchar(10) comment '是否批量上传：YES表示是；NO表示否'")
    @Enumerated(EnumType.STRING)
    private CommonFlag isUpload;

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
    @Column(name = "time_created", columnDefinition = "datetime comment '创建时间'")
    private Date timeCreated;

    @ApiModelProperty(value = "修改时间")
    @Column(name = "time_modified", columnDefinition = "datetime comment '修改时间'")
    private Date timeModified;
}
