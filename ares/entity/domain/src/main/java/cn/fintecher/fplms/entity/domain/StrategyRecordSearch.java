package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.EliminateType;
import cn.fintecher.fplms.common.enums.StrategyStatus;
import cn.fintecher.fplms.common.model.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 18:26 2020/12/18
 */

@Data
@Entity
@Table(name = "plc_strategy_record_search")
@org.hibernate.annotations.Table(appliesTo = "plc_strategy_record_search",comment = "策略运行日志")
public class StrategyRecordSearch extends BaseEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty(value = "策略Id")
    @Column(columnDefinition = "bigint(20) comment '策略Id'")
    private Long strategyId;

    @ApiModelProperty("每次运行的批次号")
    @Column(columnDefinition = "varchar(100) comment '每次运行的批次号'")
    private String batchNumber;

    @ApiModelProperty("运行状态")
    @Column(columnDefinition = "varchar(20) comment '运行状态'")
    @Enumerated(value = EnumType.STRING)
    private StrategyStatus strategyStatus;

    @ApiModelProperty("运行时间")
    @Column(columnDefinition = "datetime comment '运行时间'")
    private Date executeTime;

    @ApiModelProperty("案件数量")
    @Column(columnDefinition = "int(20) comment '案件数量'")
    private Integer caseAmount;

    @ApiModelProperty("剔除类型")
    @Column(columnDefinition = "varchar(64) comment '剔除类型'")
    @Enumerated(value = EnumType.STRING)
    private EliminateType eliminateType;
}
