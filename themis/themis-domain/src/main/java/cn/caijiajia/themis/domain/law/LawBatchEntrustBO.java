package cn.caijiajia.themis.domain.law;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * The type Law batch entrust bo.
 *
 * @author shijianpeng
 */
@Data
public class LawBatchEntrustBO implements Serializable {
    private static final long serialVersionUID = -5719599558624391278L;
    /**
     * 批次Id
     */
    private Long batchId;
    /**
     * 债权主体
     */
    private String transferSubject;
    /**
     * 客户数
     */
    private Long customerCount;
    /**
     * 案件数
     */
    private Long caseCount;
    /**
     * 案件总额
     */
    private BigDecimal totalUnpaidPrincipal;
    /**
     * 公司简称
     */
    private String companyShortName;
    /**
     * 公司全称
     */
    private String companyFullName;
}
