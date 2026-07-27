package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @author 名单剔除策略日志
 * Created by chengyuanbo on 2020/11/26
 */
@Data
@Entity
@Table(name = "plc_list_eliminate_strategy_log")
@org.hibernate.annotations.Table(appliesTo = "plc_list_eliminate_strategy_log",comment = "名单剔除策略修改日志表")
public class NameListEliminateStrategyLog extends BaseEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("名单剔除策略id")
    @Column(columnDefinition = "bigint(20) comment '策略id'")
    private Long strategyId;

    @ApiModelProperty("变更类型:CREATE,表示新增;UPDATE,表示修改")
    @Column(columnDefinition = "varchar(50) comment '变更类型:CREATE,表示新增;UPDATE,表示修改'")
    @Enumerated(EnumType.STRING)
    private OperateType operateType;

    @ApiModelProperty("审批状态:PENDING,表示待审批;PASS,表示审批通过;REJECT,表示审批拒绝")
    @Column(columnDefinition = "varchar(50) comment '审批状态:PENDING,表示待审批;PASS,表示审批通过;REJECT,表示审批拒绝'")
    @Enumerated(EnumType.STRING)
    private ApplyStatus applyStatus;

    @ApiModelProperty(notes = "账户号")
    @Column(columnDefinition = "varchar(100) COMMENT '账户号'")
    private String caseNumber;

    @ApiModelProperty(notes = "客户号")
    @Column(columnDefinition = "varchar(100) COMMENT '客户号'")
    private String customerNo;

    @ApiModelProperty("策略状态：PENDING,表示待审批；ALREADY_EFFECT,表示已生效;ALREADY_STOP,表示已停用;REJECT,表示审批拒绝")
    @Column(columnDefinition = "varchar(20) comment '策略状态：PENDING,表示待审批；ALREADY_EFFECT,表示已生效;ALREADY_STOP,表示已停用;REJECT,表示审批拒绝'")
    @Enumerated(EnumType.STRING)
    private CommonState strategyState;

    @ApiModelProperty("策略类型：ACCOUNT，表示账户剔除；CUSTOMER，表示客户剔除")
    @Column(columnDefinition = "varchar(20) comment '策略类型：ACCOUNT，表示账户剔除；CUSTOMER，表示客户剔除'")
    @Enumerated(EnumType.STRING)
    private EliminateStrategyType strategyType;

    @ApiModelProperty("剔除渠道规则json")
    @Column(columnDefinition = "varchar(3000) comment '剔除渠道规则json'")
    private String channelJson;

    @ApiModelProperty("剔除原因")
    @Column(columnDefinition = "varchar(1000) comment '剔除原因'")
    private String remark;

    @ApiModelProperty("复核人id")
    @Column(columnDefinition = "bigint(20) comment '复核人id'")
    private Long approvalId;

    @ApiModelProperty("复核人姓名")
    @Column(columnDefinition = "varchar(20) comment '复核人姓名'")
    private String approvalRealName;

    @ApiModelProperty("复核人代号")
    @Column(columnDefinition = "varchar(50) comment '复核人代号'")
    private String approvalCode;

    @ApiModelProperty("复核时间")
    @Column(columnDefinition = "datetime comment '复核时间'")
    private Date approvalTime;

    @ApiModelProperty(value = "审批意见")
    @Column(columnDefinition = "varchar(1000) comment '剔除原因'")
    private String approvalOpinion;

    @ApiModelProperty(value = "申请ID")
    @Column(columnDefinition = "bigint(20) COMMENT '申请ID'")
    private Long applyId;

}
