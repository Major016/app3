package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.Operation;
import cn.fintecher.fplms.common.model.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Description 规则码修改日志
 * @Date 2020/12/3 9:59
 **/
@Data
@Entity
@Table(name = "plc_rule_modify_log")
@org.hibernate.annotations.Table(appliesTo = "plc_rule_modify_log",comment = "规则码修改日志表")
public class RuleCodeModifyLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;

    @ApiModelProperty(notes = "规则码ID")
    @Column(columnDefinition = "bigint(20) comment '规则码ID'")
    private Long ruleId;

    @ApiModelProperty(notes = "操作类型")
    @Column(columnDefinition = "varchar(32) comment '操作类型:ADD表示新增；UPDATE表示修改'")
    @Enumerated(EnumType.STRING)
    private Operation operation;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "history_id", columnDefinition = "bigint(20) comment '修改ID'")
    @ApiModelProperty(notes = "操作历史")
    private RuleCodeHistory ruleCodeHistory;

    @ApiModelProperty(notes = "操作人Id")
    @Column(columnDefinition = "bigint(20)  comment '操作人Id'")
    private Long createdId;

    @ApiModelProperty(notes = "操作人姓名")
    @Column(columnDefinition = "varchar(64) comment '操作人姓名'")
    private String createdRealName;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

}
