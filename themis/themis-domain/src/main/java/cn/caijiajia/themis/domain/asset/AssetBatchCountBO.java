package cn.caijiajia.themis.domain.asset;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 批次统计
 *
 * @author qiumingli3368
 */
@Data
public class AssetBatchCountBO implements Serializable {
    private static final long serialVersionUID = 658598169304968642L;
    /**
     * 生成批次时纳入批次的客户数，即纳入批次的案件uid去重
     */
    private Long uidCount;
    /**
     * 生成批次时纳入批次的案件数，即纳入批次的orderNo去重
     */
    private Long caseCount;
    /**
     * 生成批次时纳入批次的案件“剩余未还本金”之和
     */
    private BigDecimal lftRepPrcSum;

    private BigDecimal totalUnpaidAmt;

    private BigDecimal paymentAmount;
}
