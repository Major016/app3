package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.model.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @ClassName: RuleEliminateStrategy
 * @Description: 规则剔除策略
 * @Author: xixi.wang
 * @Date: 2020/11/23 11:15
 * @Version: 1.0
 */
@Data
@Entity
@Table(name = "plc_rule_eliminate_strategy")
@org.hibernate.annotations.Table(appliesTo = "plc_rule_eliminate_strategy",comment = "规则剔除策略表")
public class RuleEliminateStrategy extends BaseEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("策略代码")
    @Column(columnDefinition = "varchar(16) comment '策略代码'")
    private String strategyNo;

    @ApiModelProperty("策略名称")
    @Column(columnDefinition = "varchar(128) comment '策略名称'")
    private String strategyName;

    @ApiModelProperty("策略优先级")
    @Column(columnDefinition = "int(4) comment '策略优先级'")
    private String strategyPriority;

    @ApiModelProperty("策略状态:启用、停用 ")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(64) comment '策略状态'")
    private CommonState state;

    @ApiModelProperty("审批状态:PENDING,表示待审批;PASS,表示审批通过;REJECT,表示审批拒绝")
    @Column(columnDefinition = "varchar(64) comment '审批状态:PENDING,表示待审批;PASS,表示审批通过;REJECT,表示审批拒绝'")
    @Enumerated(EnumType.STRING)
    private ApplyStatus applyStatus;

    @ApiModelProperty("剔除渠道规则")
    @Column(columnDefinition = "varchar(512) comment '剔除渠道规则'")
    private String channelJson;

    @ApiModelProperty("注记")
    @Column(columnDefinition = "varchar(256) comment '注记'")
    private String remark;

    @ApiModelProperty("修改人id")
    @Column(columnDefinition = "bigint(20) comment '修改人id'")
    private Long updateId;

    @ApiModelProperty("修改人")
    @Column(columnDefinition = "varchar(64) comment '修改人'")
    private String updateName;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updateTime;

    @ApiModelProperty("复核人id")
    @Column(columnDefinition = "bigint(20) comment '复核人id'")
    private Long applyId;

    @ApiModelProperty("复核人")
    @Column(columnDefinition = "varchar(64) comment '复核人'")
    private String applyName;

    @ApiModelProperty("复合时间")
    @Column(columnDefinition = "datetime comment '复合时间'")
    private Date applyTime;

    @ApiModelProperty("公式JSON")
    @Column(columnDefinition = "varchar(1024) comment '催收队列公式JSON'")
    private String formulaJson;

    @ApiModelProperty(value = "公式")
    @Column(columnDefinition = "varchar(1024) comment '催收队列公式'")
    private String formula;

}
