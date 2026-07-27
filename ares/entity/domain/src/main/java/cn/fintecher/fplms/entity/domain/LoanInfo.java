package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.ReasonCode;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;

/**
 * 客户订单信息
 * Created by liang on 2020/11/18.
 */
@Data
@Entity
@Table(name = "plc_loan_info")
@org.hibernate.annotations.Table(appliesTo = "plc_loan_info",comment = "订单实体表")
public class LoanInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment 'null'")
    private Long id;

    @ApiModelProperty("借据号")
    @Column(columnDefinition = "varchar(40) comment '借据号'")
    private String loanNo;

    @ApiModelProperty("客户号")
    @Column(columnDefinition = "varchar(100) comment '客户号'")
    private String caseNumber ;

    @ApiModelProperty("账号编号")
    @Column(columnDefinition = "varchar(100) comment '账号编号'")
    private String accountNo;

    @ApiModelProperty("逾期天数")
    @Column(columnDefinition = "bigint(20) comment '逾期天数'")
    private Integer overdueDays;

    @ApiModelProperty("批次号")
    @Column(columnDefinition = "varchar(40) comment '批次号'")
    private String batchNo;

    @ApiModelProperty("账户额度")
    @Column(columnDefinition = "decimal(26,10) comment '账户额度'")
    private BigDecimal accountLimit;

    @ApiModelProperty("订单状态")
    @Column(columnDefinition = "varchar(30) comment '订单状态'")
    private String orderStatus;

    @ApiModelProperty("逾期状态")
    @Column(columnDefinition = "varchar(30) comment '逾期状态'")
    private String overdueStatus;

    @ApiModelProperty("订单创建日期")
    @Column(columnDefinition = "timestamp comment '订单创建日期'")
    private Timestamp crtTime;

    @ApiModelProperty("应还日期(逾期状态)")
    @Column(columnDefinition = "datetime comment '应还日期(逾期状态)'")
    private String dueDate;

    @ApiModelProperty("账户类型")
    @Column(columnDefinition = "varchar(30) comment '账户类型'")
    private String accountType;

    @ApiModelProperty("订单类型")
    @Column(columnDefinition = "varchar(30) comment '订单类型'")
    private String orderType;

    @ApiModelProperty("最近一次缴款日")
    @Column(columnDefinition = "datetime comment '最近一次缴款日'")
    private Date lastRepaymentTime;

    @ApiModelProperty("资金渠道")
    @Column(columnDefinition = "varchar(30) comment '资金渠道'")
    private String fundChannel;

    @ApiModelProperty("放款卡银行")
    @Column(columnDefinition = "varchar(30) comment '放款卡银行'")
    private String loanCardBank;

    @ApiModelProperty("放款卡号")
    @Column(columnDefinition = "varchar(50) comment '放款卡号'")
    private String loanCardNo;

    @ApiModelProperty("订单金额")
    @Column(columnDefinition = "decimal(26,10) comment '订单金额'")
    private BigDecimal orderAmount;

    @ApiModelProperty("是否特殊资方:Y、N")
    @Column(columnDefinition = "varchar(50) comment '是否特殊资方:Y、N'")
    private String isSpecialFund;

    @ApiModelProperty("订单总期数")
    @Column(columnDefinition = "bigint(20) comment '订单总期数'")
    private Long totalStage;

    @ApiModelProperty("入逾期数（最早逾期的期数）")
    @Column(columnDefinition = "bigint(20) comment '入逾期数（最早逾期的期数）'")
    private Long minOverdueStage;

    @ApiModelProperty(value = "订单本金")
    @Column(columnDefinition = "decimal(18,6) comment '订单本金'")
    private BigDecimal orderPrinciple;

    @ApiModelProperty(value = "催收状态: 入催、出催")
    @Column(columnDefinition = "varchar(30) comment '催收状态: 入催、出催'")
    private String collectionStatus;

    @ApiModelProperty(value = "出催时间")
    @Column(columnDefinition = "datetime comment '出催时间'")
    private Date overDate;

    @ApiModelProperty(value = "创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty(value = "修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

    @ApiModelProperty("订单渠道，例HB")
    @Column(columnDefinition = "varchar(100) comment '订单渠道'")
    private String orderChannel;

    @ApiModelProperty("API渠道业务号，例_1aAOjnlcHKoRUHi-mOuexdDuBIOAw")
    @Column(columnDefinition = "varchar(350) comment 'API渠道业务号'")
    private String apiUid;

    @ApiModelProperty("数据标签：asset_trans-资产转让，lawsuit-法诉")
    @Column(columnDefinition = "varchar(50) comment '数据标签'")
    private String dataTag;

    @ApiModelProperty("渠道code")
    @Column(columnDefinition = "varchar(50) comment '渠道Code'")
    private String tenantCode;

    @Override
    public String toString() {
        return "LoanInfo{" +
                "id=" + id +
                ", loanNo='" + loanNo + '\'' +
                ", caseNumber='" + caseNumber + '\'' +
                ", accountNo='" + accountNo + '\'' +
                ", overdueDays=" + overdueDays +
                ", batchNo='" + batchNo + '\'' +
                ", accountLimit=" + accountLimit +
                ", orderStatus='" + orderStatus + '\'' +
                ", overdueStatus='" + overdueStatus + '\'' +
                ", crtTime=" + crtTime +
                ", dueDate='" + dueDate + '\'' +
                ", accountType='" + accountType + '\'' +
                ", orderType='" + orderType + '\'' +
                ", lastRepaymentTime=" + lastRepaymentTime +
                ", fundChannel='" + fundChannel + '\'' +
                ", loanCardBank='" + loanCardBank + '\'' +
                ", loanCardNo='" + loanCardNo + '\'' +
                ", orderAmount=" + orderAmount +
                ", isSpecialFund='" + isSpecialFund + '\'' +
                ", totalStage=" + totalStage +
                ", minOverdueStage=" + minOverdueStage +
                ", orderPrinciple=" + orderPrinciple +
                ", collectionStatus='" + collectionStatus + '\'' +
                ", overDate=" + overDate +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
