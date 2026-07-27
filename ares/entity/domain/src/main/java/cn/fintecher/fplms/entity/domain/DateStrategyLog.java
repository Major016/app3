package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.OperateType;
import cn.fintecher.fplms.common.model.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @ClassName: DateStrategyLog
 * @Author: xixi.wang
 * @Date: 2020/11/23 11:01
 * @Version: 1.0
 * @Description:
 */
@Data
@Entity
@Table(name = "plc_date_strategy_log")
@org.hibernate.annotations.Table(appliesTo = "plc_date_strategy_log",comment = "日期策略修改日志表")
public class DateStrategyLog extends BaseEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("日期策略id")
    @Column(columnDefinition = "bigint(20) comment '日期策略id'")
    private Long parentId;

    @ApiModelProperty("策略代码")
    @Column(columnDefinition = "varchar(20) comment '策略代码'")
    private String strategyNo;

    @ApiModelProperty("策略名称")
    @Column(columnDefinition = "varchar(128) comment '策略名称'")
    private String strategyName;

    @ApiModelProperty("所选日期")
    @Column(columnDefinition = "varchar(400) comment '所选日期'")
    private String operationDate;

    @ApiModelProperty("策略状态:启用、停用 ")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(64) comment '策略状态'")
    private CommonState state;

    @ApiModelProperty("审批状态:PENDING,表示待审批;PASS,表示审批通过;REJECT,表示审批拒绝")
    @Column(columnDefinition = "varchar(64) comment '审批状态:PENDING,表示待审批;PASS,表示审批通过;REJECT,表示审批拒绝'")
    @Enumerated(EnumType.STRING)
    private ApplyStatus applyStatus;

    @ApiModelProperty("修改人id")
    @Column(columnDefinition = "bigint(20) comment '修改人id'")
    private Long updateId;

    @ApiModelProperty("修改人")
    @Column(columnDefinition = "varchar(64) comment '修改人'")
    private String updateName;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updateTime;

    @ApiModelProperty("注记")
    @Column(columnDefinition = "varchar(500) comment '注记'")
    private String remark;

    @ApiModelProperty("变更类型")
    @Column(columnDefinition = "varchar(64) comment '变更类型'")
    @Enumerated(EnumType.STRING)
    private OperateType changeType;

}
