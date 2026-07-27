package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.model.BaseEntity;
import cn.fintecher.fplms.common.model.BaseNewEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;


/**
 * @Author: jian.li
 * @Description: 申请历史
 * @Date 2018/10/10
 */
@Data
@Entity
@Table(name = "plc_case_apply_record_history")
@org.hibernate.annotations.Table(appliesTo = "plc_case_apply_record_history",comment = "案件申请历史表")
public class CaseApplyRecordHistory extends BaseNewEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("申请号")
    @Column(columnDefinition = "varchar(50) COMMENT '申请号'")
    private String applyNo;

    @ApiModelProperty(value = "申请类型")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) COMMENT '申请类型'")
    private ApplyCategory applyCategory;

    @ApiModelProperty(value = "申请人ID")
    @Column(columnDefinition = "bigint(20) COMMENT '申请人ID'")
    private Long applyUserId;

    @ApiModelProperty(value = "申请人真实姓名")
    @Column(columnDefinition = "varchar(200) COMMENT '申请人真实姓名'")
    private String applyRealName;

    @ApiModelProperty("申请时间")
    @Column(columnDefinition = "datetime comment '申请时间'")
    private Date applyTime;

    @ApiModelProperty(value = "任务代码")
    @Column(columnDefinition = "varchar(50) COMMENT '任务code'")
    private String taskCode;


    @ApiModelProperty(value = "当前步数")
    @Column(columnDefinition = "int(4) comment '当前步数'")
    private Integer step;

    @ApiModelProperty(value = "审核状态")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) COMMENT '审核状态'")
    private ApplyStatus applyStatus;

    @ApiModelProperty(value = "审批意见")
    @Column(columnDefinition = "varchar(200) COMMENT '审批意见'")
    private String approvalOpinion;

    @ApiModelProperty(value = "审批时间")
    @Column(columnDefinition = "datetime comment '审批时间'")
    private Date approvalTime;

    @ApiModelProperty(value = "审批人ID")
    @Column(columnDefinition = "bigint(20) COMMENT '审批人ID'")
    private Long approvalUserId;

    @ApiModelProperty(value = "审批人姓名")
    @Column(columnDefinition = "varchar(200) COMMENT '审批人姓名'")
    private String approvalRealName;

}
