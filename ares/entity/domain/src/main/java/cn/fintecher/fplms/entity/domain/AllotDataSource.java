package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.model.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

/** 分案数据源明细
 * @Author: chenyuhu
 * @Date: 2021/6/19 13:53
 * @Description:
 */
@Data
@Entity
@Table(name = "plc_allot_data_source")
@org.hibernate.annotations.Table(appliesTo = "plc_allot_data_source",comment = "分案数据源明细")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class AllotDataSource  {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("用户ID")
    @Column(name = "uid", columnDefinition = "varchar(350) COMMENT '用户ID'")
    private String uid;

    @ApiModelProperty("客户号")
    @Column(name = "customer_no", columnDefinition = "varchar(100) COMMENT '客户号'")
    private String customerNo;

    @ApiModelProperty("规则码Code")
    @Column(name = "rule_code", columnDefinition = "varchar(50) COMMENT '规则码Code'")
    private String ruleCode;

    @ApiModelProperty("决策码")
    @Column(name = "strategy_code", columnDefinition = "varchar(50) COMMENT '决策码'")
    private String strategyCode;

    @ApiModelProperty("短信模版")
    @Column(name = "sms_template", columnDefinition = "varchar(50) COMMENT '短信模版'")
    private String smsTemplate;

    @ApiModelProperty("律师函模版")
    @Column(name = "law_template", columnDefinition = "varchar(50) COMMENT '律师函模版'")
    private String lawTemplate;

    @ApiModelProperty("停催状态")
    @Column(name = "stop_collection_status", columnDefinition = "varchar(30) COMMENT '停催状态'")
    private String stopCollectionStatus;

    @ApiModelProperty("客户逾期总金额")
    @Column(name = "total_overdue_amount", columnDefinition = "decimal(18,6) COMMENT '客户逾期总金额'")
    private BigDecimal totalOverdueAmount;

    @ApiModelProperty("逾期天数")
    @Column(columnDefinition = "bigint(20) comment '逾期天数'")
    private Integer overdueDays;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;
}
