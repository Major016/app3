package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.annotation.ExcelAnno;
import cn.fintecher.fplms.common.enums.AllocatedStatus;
import cn.fintecher.fplms.common.enums.FollowupStatus;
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
@Table(name = "plc_recommend_case")
@org.hibernate.annotations.Table(appliesTo = "plc_recommend_case", comment = "智能推荐需分案案件")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class PlcRecommendCase implements Serializable {

    private static final long serialVersionUID = -1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @Column(name = "case_number", columnDefinition = "varchar(350) COMMENT '客户号'")
    @ApiModelProperty(notes = "客户号")
    private String caseNumber;

    @Column(columnDefinition = "varchar(128) COMMENT '批次号'")
    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("规则码")
    @Column(columnDefinition = "varchar(128) comment '规则码'")
    private String  ruleCode;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;
}
