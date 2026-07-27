package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.EntityType;
import cn.fintecher.fplms.common.enums.OperateType;
import cn.fintecher.fplms.common.model.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @author
 * 实体ID策略配置日志
 * Created by chengyuanbo on 2020/11/17
 */
@Data
@Entity
@Table(name = "plc_entity_id_strategy_config_log")
@org.hibernate.annotations.Table(appliesTo = "plc_entity_id_strategy_config_log",comment = "实体ID策略修改日志表")
public class EntityIdStrategyConfigLog extends BaseEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("实体ID策略id")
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

    @ApiModelProperty("策略状态：ENABLED,表示启用；DISABLED,表示停用;")
    @Column(columnDefinition = "varchar(20) comment '策略状态：ENABLED,表示启用；DISABLED,表示停用;'")
    @Enumerated(EnumType.STRING)
    private CommonState commonState;

    @ApiModelProperty("策略名称")
    @Column(columnDefinition = "varchar(50) comment '策略名称'")
    private String strategyName;

    @ApiModelProperty("优先级")
    @Column(columnDefinition = "varchar(20) comment '优先级'")
    private String priorityNo;

    @ApiModelProperty("实体类型：A,表示A；C,表示C,X,表示X")
    @Column(columnDefinition = "varchar(50) comment '实体类型：A,表示A；C,表示C,X,表示X'")
    @Enumerated(EnumType.STRING)
    private EntityType entityType;

    @ApiModelProperty("实体编码")
    @Column(columnDefinition = "varchar(20) comment '实体编码'")
    private String entityCode;

    @ApiModelProperty("实体编码含义")
    @Column(columnDefinition = "varchar(1000) comment '实体编码含义'")
    private String entityCodeMeaning;

    @ApiModelProperty("策略注记")
    @Column(columnDefinition = "varchar(2000) comment '策略注记'")
    private String strategyNotes;

    @ApiModelProperty("公式JSON")
    @Column(columnDefinition = "varchar(1000) comment '策略公式JSON'")
    private String formulaJson;

    @ApiModelProperty(value = "公式sql(数据库使用)")
    @Column(columnDefinition = "varchar(500) comment '策略公式sql'")
    private String formulaSql;

    @ApiModelProperty("审批人id")
    @Column(columnDefinition = "bigint(20) comment '审批人id'")
    private Long approvalId;

    @ApiModelProperty("审批人姓名")
    @Column(columnDefinition = "varchar(20) comment '审批人姓名'")
    private String approvalRealName;

    @ApiModelProperty("审批人代号")
    @Column(columnDefinition = "varchar(50) comment '审批人代号'")
    private String approvalCode;

    @ApiModelProperty("审批时间")
    @Column(columnDefinition = "datetime comment '审批时间'")
    private Date approvalTime;

    @ApiModelProperty(value = "申请ID")
    @Column(columnDefinition = "bigint(20) COMMENT '申请ID'")
    private Long applyId;

}
