package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @author admin
 * @Description 规则码操作历史
 * @Date 2020/12/3 10:02
 **/
@Data
@Entity
@Table(name = "plc_rule_history")
@org.hibernate.annotations.Table(appliesTo = "plc_rule_history",comment = "规则码操作历史")
public class RuleCodeHistory  implements Serializable {
    private static final long serialVersionUID = -1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;

    @ApiModelProperty("规则码")
    @Column(columnDefinition = "varchar(128) comment '规则码'")
    private String ruleCode;

    @ApiModelProperty("规则码名称")
    @Column(columnDefinition = "varchar(64) comment '规则码名称'")
    private String ruleName;

    @ApiModelProperty(notes = "催收类型")
    @Column(columnDefinition = "varchar(32) comment '催收类型:TEL表示电催；OUTER表示委外；'")
    @Enumerated(EnumType.STRING)
    private RuleCategory ruleCategory;

    @ApiModelProperty(notes = "启用状态")
    @Column(columnDefinition = "varchar(32) comment '启用标识:ENABLED表是开启；DISABLED表示停用'")
    @Enumerated(EnumType.STRING)
    private CommonState status;

    @ApiModelProperty(notes = "留案到期日期")
    @Column(columnDefinition = "varchar(32) comment '留案到期日期:'")
    @Enumerated(EnumType.STRING)
    private LockEndDate lockEndDate;

    @ApiModelProperty(notes = "到期日期")
    @Column(columnDefinition = "datetime comment '到期日期'")
    private Date expireDate;

    @Column(columnDefinition = "int(4) comment '锁定月'")
    @ApiModelProperty("锁定月")
    private Integer expireMonth;

    @Column(columnDefinition = "int(4) comment '锁定日'")
    @ApiModelProperty("锁定日")
    private Integer expireDay;

    @ApiModelProperty(notes = "资源填充方式")
    @Column(columnDefinition = "varchar(32) comment '资源填充方式：NUMBER_AVERAGE表示户数均分；NUMBER_WATER表示户数注水；'")
    @Enumerated(EnumType.STRING)
    private DistributionMode distributionMode;

    @ApiModelProperty(notes = "规则码描述")
    @Column(columnDefinition = "varchar(500) comment '规则码描述'")
    private String ruleRemark;

    @ApiModelProperty(notes = "委外方式")
    @Column(columnDefinition = "varchar(64) comment '委外方式'")
    @Enumerated(EnumType.STRING)
    private OutSourceWay outSourceWay;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

}
