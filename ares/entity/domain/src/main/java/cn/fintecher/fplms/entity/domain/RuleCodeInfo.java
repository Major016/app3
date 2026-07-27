package cn.fintecher.fplms.entity.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @author wdy
 * @date 2021-12-22
 */
@Data
@Entity
@Table(name = "plc_rule_code_info")
@org.hibernate.annotations.Table(appliesTo = "plc_rule_code_info", comment = "规则码变更日志表")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RuleCodeInfo implements Serializable {
    private static final long serialVersionUID = -5220169062315996647L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id",columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;

    @Column(name = "uid", columnDefinition = "varchar(100) COMMENT '用户ID'")
    @ApiModelProperty(notes = "用户ID")
    private String uid;

    @Column(name = "case_number", columnDefinition = "varchar(100) COMMENT '客户号'")
    @ApiModelProperty(notes = "客户号")
    private String caseNumber;

    @Column(name = "current_rule_code", columnDefinition = "varchar(50) COMMENT '当前规则码'")
    @ApiModelProperty(notes = "当前规则码")
    private String currentRuleCode;

    @Column(name = "before_rule_code", columnDefinition = "varchar(50) COMMENT '前一规则码'")
    @ApiModelProperty(notes = "前一规则码")
    private String beforeRuleCode;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;
}
