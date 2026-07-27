package cn.caijiajia.collectionmeasure.domain.perform;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * PerformComparisonRatioDetail
 *
 * @author shijianpeng
 */
@Data
public class PerformComparisonRatioDetail implements Serializable {
    private static final long serialVersionUID = -4942063994452030177L;
    /**
     * 录入类型
     */
    private String inputType;
    /**
     * 明细序号
     */
    private Integer detailReorder;
    /**
     * 定义域-上限
     */
    private BigDecimal definitionMin;
    /**
     * 定义域-下限
     */
    private BigDecimal definitionMax;
    /**
     * 值域-上限
     */
    private BigDecimal valueMin;
    /**
     * 值域-下限
     */
    private BigDecimal valueMax;
    /**
     * 差值
     */
    private BigDecimal differenceValue;
}
