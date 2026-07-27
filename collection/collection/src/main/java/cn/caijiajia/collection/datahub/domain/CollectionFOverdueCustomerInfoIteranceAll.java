package cn.caijiajia.collection.datahub.domain;

import java.math.BigDecimal;
import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * (CollectionFOverdueCustomerInfoIteranceAll)实体类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "collection_f_overdue_customer_info_iterance_all")
public class CollectionFOverdueCustomerInfoIteranceAll {

    /**
     * 自增ID
     */
    @Column(name = "id")
    private Long id;

    /**
     * 外部自增ID
     */
    @Id
    @Column(name = "etl_id")
    private Long etlId;

    /**
     * 客户号
     */
    @Column(name = "cus_no")
    private String cusNo;

    /**
     * 用户id
     */
    @Column(name = "uid")
    private String uid;

    /**
     * 客户总贷款余额
     */
    @Column(name = "tot_lon_amt")
    private BigDecimal totLonAmt;

    /**
     * 客户额度使用率
     */
    @Column(name = "lmt_rat")
    private BigDecimal lmtRat;

    /**
     * 客户总欠款金额
     */
    @Column(name = "deb_sum")
    private BigDecimal debSum;

    /**
     * 客户A-CODE余额
     */
    @Column(name = "a_cod_sum")
    private BigDecimal aCodSum;

    /**
     * 客户M6余额
     */
    @Column(name = "in_m6")
    private BigDecimal inM6;

    /**
     * 客户M5余额
     */
    @Column(name = "in_m5")
    private BigDecimal inM5;

    /**
     * 客户M4余额
     */
    @Column(name = "in_m4")
    private BigDecimal inM4;

    /**
     * 客户M3余额
     */
    @Column(name = "in_m3")
    private BigDecimal inM3;

    /**
     * 客户M2余额
     */
    @Column(name = "in_m2")
    private BigDecimal inM2;

    /**
     * 客户M1余额
     */
    @Column(name = "in_m1")
    private BigDecimal inM1;

    /**
     * 客户M0余额
     */
    @Column(name = "in_m0")
    private BigDecimal inM0;

    /**
     * 历史最大逾期金额
     */
    @Column(name = "max_ovd_amt")
    private BigDecimal maxOvdAmt;

    /**
     * 批次号
     */
    @Column(name = "bat_no")
    private String batNo;

    /**
     * 跑数时间
     */
    @Column(name = "rcd_tim")
    private Date rcdTim;

}