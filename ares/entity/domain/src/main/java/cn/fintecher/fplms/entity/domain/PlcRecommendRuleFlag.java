package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.annotation.ExcelAnno;
import cn.fintecher.fplms.common.enums.AllocatedStatus;
import cn.fintecher.fplms.common.enums.FollowupStatus;
import cn.fintecher.fplms.common.enums.RecommendRuleFlagStatus;
import cn.fintecher.fplms.common.enums.RuleCategory;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @Author: SunHao
 * @Description: 逾期信息
 * @Date 2018/9/11
 */
@Data
@Entity
@Table(name = "plc_recommend_rule_flag")
@org.hibernate.annotations.Table(appliesTo = "plc_recommend_rule_flag", comment = "智能推荐规则码分案标识")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class PlcRecommendRuleFlag implements Serializable {

    private static final long serialVersionUID = -1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @Column(columnDefinition = "varchar(128) COMMENT '批次号'")
    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("规则码")
    @Column(columnDefinition = "varchar(128) comment '规则码'")
    private String  ruleCode;

    @ApiModelProperty(notes = "状态")
    @Column(columnDefinition = "varchar(64) comment '规则码分案状态,READY:可分案;RUNING:分案中;DONE:分案完成")
    @Enumerated(EnumType.STRING)
    private RecommendRuleFlagStatus status;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;
}
