package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.EliminateStrategyType;
import cn.fintecher.fplms.common.model.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @author 名单剔除策略
 * Created by chengyuanbo on 2020/11/26
 */
@Data
@Entity
@Table(name = "plc_list_eliminate_strategy")
@org.hibernate.annotations.Table(appliesTo = "plc_list_eliminate_strategy",comment = "名单剔除策略表")
public class NameListEliminateStrategy extends BaseEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty(notes = "账户号（账户剔除专用）")
    @Column(columnDefinition = "varchar(100) COMMENT '账户号（账户剔除专用）'")
    private String caseNumber;

    @ApiModelProperty(notes = "客户号")
    @Column(columnDefinition = "varchar(100) COMMENT '客户号'")
    private String customerNo;

    @ApiModelProperty("策略状态:ENABLED,启用;DISABLED:停用")
    @Column(columnDefinition = "varchar(20) comment '策略状态:ENABLED,启用;DISABLED:停用'")
    @Enumerated(EnumType.STRING)
    private CommonState strategyState;

    @ApiModelProperty("审批状态:PENDING,表示待审批;PASS,表示审批通过;REJECT,表示审批拒绝")
    @Column(columnDefinition = "varchar(64) comment '审批状态:PENDING,表示待审批;PASS,表示审批通过;REJECT,表示审批拒绝'")
    @Enumerated(EnumType.STRING)
    private ApplyStatus applyStatus;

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

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updateTime;

}
