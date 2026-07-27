package cn.caijiajia.collectionmeasure.domain.perform;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * PerformComparisonRatio
 *
 * @author shijianpeng
 */
@Data
public class PerformComparisonRatio implements Serializable {
    private static final long serialVersionUID = -6150529018418954860L;
    /**
     * 系数code
     */
    private String ratioCode;
    /**
     * 系数序号
     */
    private Integer ratioReorder;
    /**
     * 范围最小值
     */
    private Integer rangeMin;
    /**
     * 范围最大值
     */
    private Integer rangeMax;
    /**
     * 是否全部
     */
    private String isAll;
    /**
     * 系数明细
     */
    private List<PerformComparisonRatioDetail> performComparisonRatioDetailList;
}
