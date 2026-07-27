package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.BaseNewEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;
import java.util.List;

/**
 * @Author: qijigui
 * @Date: 2018-09-18 13:41
 * @Description: 案件申请实体 申请协催，留案，诉讼，反欺诈
 */
@Data
@Entity
@Table(name = "plc_case_apply_record")
@org.hibernate.annotations.Table(appliesTo = "plc_case_apply_record",comment = "案件申请表")
public class CaseApplyRecord extends BaseNewEntity {
    private static final long serialVersionUID = -1L;

    @ApiModelProperty("申请号")
    @Column(name = "apply_no",nullable = false,columnDefinition = "varchar(50) COMMENT '申请号'")
    private String applyNo;

    @ApiModelProperty("客户号")
    @Column(columnDefinition = "varchar(50) COMMENT '客户号'")
    private String caseNumber;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "apply_no",referencedColumnName = "apply_no")
    private List<OutSourceBatchRecordTemp> outSourceBatchRecordTemps;

    @ApiModelProperty("申请类型")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) COMMENT '申请类型'")
    private ApplyCategory applyCategory;

    @ApiModelProperty(value = "申请人ID")
    @Column(columnDefinition = "bigint(20) COMMENT '申请人ID'")
    private Long applyUserId;

    @ApiModelProperty("申请人姓名")
    @Column(columnDefinition = "varchar(100) COMMENT '申请人姓名'")
    private String applyRealName;

    @ApiModelProperty("申请人部门Id")
    @Column(columnDefinition = "bigint(20) COMMENT '申请人部门Id'")
    private Long applyUserDeptId;

    @ApiModelProperty("申请人部门名称")
    @Column(columnDefinition = "varchar(50) COMMENT '申请人部门名称'")
    private String applyUserDeptName;

    @ApiModelProperty("申请时间")
    @Column(columnDefinition = "datetime comment '申请时间'")
    private Date applyTime;

    @ApiModelProperty("审核状态")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) COMMENT '审核状态'")
    private ApplyStatus applyStatus;

    @ApiModelProperty("审核时间")
    @Column(columnDefinition = "datetime comment '审核时间'")
    private Date checkTime;

    @ApiModelProperty("申请说明")
    @Column(columnDefinition = "varchar(1000) COMMENT '申请说明'")
    private String applyDescription;

    @ApiModelProperty(value = "审批进度")
    @Column(columnDefinition = "int(4) comment '审批进度'")
    private Integer step;

    @Column(columnDefinition = "varchar(50) COMMENT '任务名称'")
    @ApiModelProperty(notes = "任务代码")
    private String taskCode;

    @ApiModelProperty(value = "备注")
    @Column(columnDefinition = "varchar(512) comment '备注'")
    private String remark;

    @ApiModelProperty("bpm单号")
    @Column(name = "bpm_no",nullable = false,columnDefinition = "varchar(50) COMMENT 'bpm单号'")
    private String bpmNo;

    @ApiModelProperty("过期时间")
    @Column(columnDefinition = "datetime COMMENT '过期时间'")
    private Date overdueTime;

    @ApiModelProperty("申请人动态部门名称（可能记录的是一级或二级或三级部门名称）")
    @Column(columnDefinition = "varchar(50) DEFAULT NULL COMMENT '申请人动态部门名称（可能记录的是一级或二级或三级部门名称）'")
    private String applyUserDynamicDeptName;
}
