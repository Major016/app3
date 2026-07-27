package cn.caijiajia.collection.domain;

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
 * (OverdueOrderInfoIteranceAll)实体类
 *
 * @author makejava
 * @since 2020-06-23 16:00:18
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "overdue_order_info_iterance_all")
public class OverdueOrderInfoIteranceAll {

    /**
     * 自增ID
     */
    @Id
    @Column(name = "id")
    private Long id;

    /**
     * 外部自增ID
     */
    @Column(name = "etl_id")
    private Long etlId;

    /**
     * 订单号
     */
    @Column(name = "ord_no")
    private String ordNo;

    /**
     * 客户号
     */
    @Column(name = "cus_no")
    private String cusNo;

    /**
     * 账户号
     */
    @Column(name = "act_no")
    private String actNo;

    /**
     * 逾期本金
     */
    @Column(name = "ovd_prc")
    private BigDecimal ovdPrc;

    /**
     * 手续费
     */
    @Column(name = "ovd_fee")
    private BigDecimal ovdFee;

    /**
     * 滞纳金
     */
    @Column(name = "ovd_lat_fee")
    private BigDecimal ovdLatFee;

    /**
     * 逾期利息
     */
    @Column(name = "ovd_its")
    private BigDecimal ovdIts;

    /**
     * 复利
     */
    @Column(name = "cop")
    private BigDecimal cop;

    /**
     * 逾期总金额
     */
    @Column(name = "ovd_sum")
    private BigDecimal ovdSum;

    /**
     * 贷款余额
     */
    @Column(name = "lon_sum")
    private BigDecimal lonSum;

    /**
     * 订单金额
     */
    @Column(name = "ord_amt")
    private BigDecimal ordAmt;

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

    /**
     * 创建者
     */
    @Column(name = "created_by")
    private String createdBy;

    /**
     * 修改者
     */
    @Column(name = "updated_by")
    private String updatedBy;

    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private Date createdAt;

    /**
     * 修改时间
     */
    @Column(name = "updated_at")
    private Date updatedAt;


}