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
@Table(name = "plc_out_source_ftp_customer_info")
public class PlcOutsourceFtpCustomerInfo implements Serializable {

    private static final long serialVersionUID = -8534735890353062101L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @Column(name = "batch_no",  columnDefinition = "varchar(50) comment '批次号'")
    private String batchNo;

    @Column(name = "hand_count", columnDefinition = "int(11) comment '手别'")
    private Integer handCount;


    @Column(name = "uid",  columnDefinition = "varchar(50) comment 'uid'")
    private String uid;

    @Column(name = "customer_no",  columnDefinition = "varchar(45) comment '客户号'")
    private String customerNo;

    @Column(name = "name",  columnDefinition = "varchar(45) comment '客户姓名'")
    private String name;

    @Column(name = "mobile",  columnDefinition = "varchar(45) comment '手机号'")
    private String mobile;

    @Column(name = "identification_no",  columnDefinition = "varchar(45) comment '身份证号'")
    private String identificationNo;

    @Column(name = "exceed_quantity",  columnDefinition = "int(11) comment '逾期笔数'")
    private Integer exceedQuantity;

    @Column(name = "first_loan_at",  columnDefinition = "datetime comment '首次借款时间'")
    private Date firstLoanAt;

    @Column(name = "max_overdue_days",  columnDefinition = "int(11) comment '最大逾期天数'")
    private Integer exceedDay;

    @Column(name = "credit_limit",  columnDefinition = "int(11) comment '信用额度'")
    private Integer creditLimit;

    @Column(name = "amount",  columnDefinition = "int(11) comment '贷款总金额'")
    private Integer amount;

    @Column(name = "all_exceed_amount",  columnDefinition = "int(11) comment '逾期及未来金额'")
    private Integer allExceedAmount;

    @Column(name = "maxExceedStage",  columnDefinition = "int(11) comment '逾期最大期数'")
    private Integer maxExceedStage;

    @Column(name = "exceed_status",  columnDefinition = "varchar(45) comment '当前逾期状态'")
    private String exceedStatus;

    @Column(name = "exceed_amount",  columnDefinition = "int(11) comment '逾期金额'")
    private Integer exceedAmount;

    @Column(name = "close_name",  columnDefinition = "varchar(200) comment '紧急联系人姓名'")
    private String closeName;

    @Column(name = "close_mobile",  columnDefinition = "varchar(20) comment '紧急联系人手机号'")
    private String closeMobile;

    @Column(name = "common_name",  columnDefinition = "varchar(200) comment '一般联系人姓名'")
    private String commonName;

    @Column(name = "common_mobile",  columnDefinition = "varchar(20) comment '一般联系人手机号'")
    private String commonMobile;

    @Column(name = "company_name",  columnDefinition = "varchar(100) comment '公司名称'")
    private String companyName;

    @Column(name = "ident_address",  columnDefinition = "varchar(200) comment '身份证地址'")
    private String identAddress;

    @Column(name = "credit_card_no",  columnDefinition = "varchar(350) comment '信用卡卡号'")
    private String creditCardNo;

    @Column(name = "deleted_flag",  columnDefinition = "int(11) comment '软删除标识(0：未删除；1：已删除)'")
    private Integer deletedFlag;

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

    @Column(name = "is_special_customer",  columnDefinition = "char(1) comment '是否专项客户标识(Y:是,N:否)'")
    private String special;

    @Column(name = "complain_point",  columnDefinition = "varchar(500) comment '投诉点'")
    private String complainPoint;

    @Column(name = "principal",  columnDefinition = "int(11) comment '放款本金'")
    private Integer principal;

    @Column(name = "is_api_customer",  columnDefinition = "varchar(10) comment '是否是API客户标识'")
    private String customerIdentification;

    @Column(name = "exceed_principal",  columnDefinition = "int(11) comment '逾期本金'")
    private Integer exceedPrincipal;

    @Column(name = "unpaid_amount",  columnDefinition = "int(11) comment '未到期金额'")
    private Integer unpaidAmount;

    /**
     * 临时字段
     * 是否易诉，是/否
     * 非数据库表映射字段
     */
    @Transient
    private String complaint;

    @Column(name = "cust_tags",  columnDefinition = "text comment '客户标签'")
    private String custTags;

}


