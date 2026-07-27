package cn.fintecher.fplms.entity.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "plc_out_source_ftp_order_info")
public class PlcOutsourceFtpOrderInfo implements Serializable {

    private static final long serialVersionUID = -7496010869386394883L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @Column(name = "batch_no",  columnDefinition = "varchar(50) comment '批次号'")
    private String batchNo;

    @Column(name = "uid",  columnDefinition = "varchar(50) comment 'uid'")
    private String uid;

    @Column(name = "customer_no",  columnDefinition = "varchar(45) comment '客户号'")
    private String customerNo;

    @Column(name = "order_no",  columnDefinition = "varchar(45) comment '客户号'")
    private String orderNo;

    @Column(name = "amount",  columnDefinition = "int(11) comment '贷款总金额'")
    private Integer amount;

    @Column(name = "principal",  columnDefinition = "int(11) comment '放款本金'")
    private Integer principal;

    @Column(name = "all_exceed_amount",  columnDefinition = "int(11) comment '逾期及未来金额'")
    private Integer allExceedAmount;

    @Column(name = "max_exceed_stage",  columnDefinition = "int(11) comment '逾期最大期数'")
    private Integer maxExceedStage;

    @Column(name = "exceed_status",  columnDefinition = "varchar(45) comment '当前逾期状态'")
    private String exceedStatus;

    @Column(name = "exceed_amount",  columnDefinition = "int(11) comment '逾期金额'")
    private Integer exceedAmount;

    @Column(name = "is_delevery",  columnDefinition = "varchar(45) comment '是否推送'")
    private String isDelevery;

    @Column(name = "created_by",  columnDefinition = "varchar(50) comment '创建者'")
    private String createdBy;

    @Column(name = "updated_by",  columnDefinition = "varchar(50) comment '修改者'")
    private String updatedBy;

    @Column(name = "deleted_by",  columnDefinition = "varchar(50) comment '删除者'")
    private String deletedBy;

    @Column(name = "created_at",  columnDefinition = "timestamp comment '创建时间'")
    private Date createdAt;

    @Column(name = "updated_at",  columnDefinition = "timestamp comment '修改时间'")
    private Date updatedAt;

    @Column(name = "deleted_at",  columnDefinition = "timestamp comment '删除时间'")
    private Date deletedAt;

    @Column(name = "deleted_flag",  columnDefinition = "int(11) comment '软删除标识(0：未删除；1：已删除)'")
    private Integer deletedFlag;

    @Column(name = "overdue_principal",  columnDefinition = "int(11) comment '逾期本金'")
    private Integer overDuePrin;

    @Column(name = "interest",  columnDefinition = "int(11) comment '剩余利息'")
    private Integer interest;

    @Column(name = "guarantee_fee",  columnDefinition = "int(11) comment '剩余担保费'")
    private Integer guaranteeFee;

    @Column(name = "amc_fee",  columnDefinition = "int(11) comment '剩余资产管理咨询费'")
    private Integer amcFee;

    @Column(name = "overdue_late_fee",  columnDefinition = "int(11) comment '违约金'")
    private Integer overDueLateFee;

    @Column(name = "overdue_interest",  columnDefinition = "int(11) comment '逾期利息'")
    private Integer overDueInt;

    @Column(name = "loan_term",  columnDefinition = "int(11) comment '分期数'")
    private Integer loanListLoanTerm;

    @Column(name = "withdraw_date",  columnDefinition = "timestamp comment '删除时间'")
    private Date loanListWithdrawDate;

    @Column(name = "overdue_days",  columnDefinition = "int(11) comment '逾期天数'")
    private Integer overDueDays;

    @Column(name = "bank",  columnDefinition = "varchar(50) comment '资方'")
    private String loanListBank;

    @Column(name = "channel",  columnDefinition = "varchar(50) comment '渠道'")
    private String channel;

    @Column(name = "exceed_principal",  columnDefinition = "int(11) comment '逾期本金'")
    private Integer exceedPrincipal;

    @Column(name = "unpaid_amount",  columnDefinition = "int(11) comment '未到期金额'")
    private Integer unpaidAmount;

}
