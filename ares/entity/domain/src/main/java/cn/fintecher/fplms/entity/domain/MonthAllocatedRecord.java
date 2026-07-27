package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.CollectionType;
import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.common.model.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 月度经办分案信息
 */
@Entity
@Table(name = "plc_month_allocated_rec")
@org.hibernate.annotations.Table(appliesTo = "plc_month_allocated_rec",comment = "月度分案记录")
@Data
public class MonthAllocatedRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;

    @ApiModelProperty("经办Id")
    @Column(columnDefinition = "bigint(20) COMMENT '经办Id'")
    private Long userId;

    @ApiModelProperty("经办代码")
    @Column(columnDefinition = "varchar(64) COMMENT '经办代码'")
    private String handleCode;

    @ApiModelProperty("规则码")
    @Column(columnDefinition = "varchar(128) COMMENT '规则码Code'")
    private String ruleCode;

    @ApiModelProperty("当前年")
    @Column(columnDefinition = "int(4) COMMENT '当前年'")
    private Integer allocatedYear;

    @ApiModelProperty("当前月")
    @Column(columnDefinition = "int(4) COMMENT '当前年'")
    private Integer allocatedMonth;

    @ApiModelProperty("已分配数量")
    @Column(columnDefinition = "int COMMENT '已分配数量'")
    private Integer allocatedNumber =0;

    @ApiModelProperty("已分配金额")
    @Column(columnDefinition = "decimal(20,5) comment '已分配金额'")
    private BigDecimal allocatedAmount = BigDecimal.ZERO;

    @ApiModelProperty("案件属性")
    @Column(columnDefinition = "varchar(50) comment '案件属性： MAJOR主催；ASSIST 协催；'")
    @Enumerated(EnumType.STRING)
    private TurnProperty turnProperty;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "varchar(64) comment '创建时间'")
    private String createdName;

    @ApiModelProperty("修改人姓名")
    @Column(columnDefinition = "varchar(64) comment '修改人姓名'")
    private String updatedName;
}
