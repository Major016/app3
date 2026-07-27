package cn.fintecher.fplms.entity.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

/**
 */
@Data
@Entity
@Table(name = "plc_repay_result_record")
@org.hibernate.annotations.Table(appliesTo = "plc_repay_result_record",comment = "当日实时还款记录表")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class RepayResultRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ApiModelProperty("客户号")
    @Column(columnDefinition = "varchar(350) COMMENT '客户号'")
    private String caseNumber;

    @ApiModelProperty("订单号")
    @Column(columnDefinition = "varchar(350) comment '订单号'")
    private String orderNo;

    @ApiModelProperty("客户的UID")
    @Column(columnDefinition = "varchar(350) comment '客户的UID'")
    private String uid;

    @ApiModelProperty("扣款流水号")
    @Column(columnDefinition = "varchar(350) comment '扣款流水号'")
    private String deductBillNo;

    @ApiModelProperty("实际入账金额")
    @Column(columnDefinition = "decimal(18,6) comment '实际入账金额'")
    private BigDecimal repayAmount;

    @ApiModelProperty("入账结束时间")
    @Column(columnDefinition = "datetime comment '入账结束时间'")
    private Date recordEndedAt;

    @ApiModelProperty("更新状态0：未更新 1：已更新")
    @Column(columnDefinition = "varchar(2) comment '更新状态0：未更新 1：已更新'")
    private String status;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'", updatable = false, insertable = false)
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'", updatable = false, insertable = false)
    private Date updatedAt;

    @ApiModelProperty("还款金额逾期部分")
    @Column(columnDefinition = "decimal(18,6) comment '还款金额逾期部分'")
    private BigDecimal repayOverdueAmount;
}
