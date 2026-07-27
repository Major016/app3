package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feiyang.duan
 * @Description 规则码算法配置表
 * @Date 2022年08月23日17:45:14
 **/
@Data
@Entity
@Table(name = "plc_rule_code_algorithm")
@org.hibernate.annotations.Table(appliesTo = "plc_rule_code_algorithm",comment = "规则码算法配置表")
public class RuleCodeAlgorithm implements Serializable{

    private static final long serialVersionUID = -1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ApiModelProperty("规则码")
    @Column(columnDefinition = "varchar(128) comment '规则码'")
    private String ruleCode;

    @ApiModelProperty("规避类型")
    @Column(columnDefinition = "varchar(64) comment '规避类型'")
    private String avoidType;

    @ApiModelProperty("金额取值类型")
    @Column(columnDefinition = "varchar(64) comment '金额取值类型'")
    private String amountType;

    @ApiModelProperty("资源分配取值类型")
    @Column(columnDefinition = "varchar(64) comment '资源分配取值类型'")
    private String resourceType;

    @ApiModelProperty("批次手别")
    @Column(columnDefinition = "varchar(64) comment '批次手别'")
    private String handLevel;

    @ApiModelProperty("差值范围(单位%)")
    @Column(columnDefinition = "tinyint(3) comment '差值范围(单位%)'")
    private Byte gapLimit;

    @ApiModelProperty("平衡因子系数")
    @Column(columnDefinition = "decimal(18,6) comment '平衡因子系数'")
    private BigDecimal balanceFactor;

    @ApiModelProperty("创建人id")
    @Column(columnDefinition = "bigint(20) comment '创建人id'")
    private Long creator;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

}
