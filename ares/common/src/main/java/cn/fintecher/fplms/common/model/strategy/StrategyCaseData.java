package cn.fintecher.fplms.common.model.strategy;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author: jian.li
 * @Description: 策略案件数据 执行策略时，需要将案件转为该类型
 * @Date 2018/12/19
 */
@Data
public class StrategyCaseData {

    @ApiModelProperty(value = "任务ID")
    private Long id;

    @ApiModelProperty(value = "案件ID")
    private Long caseId;

    @ApiModelProperty(value = "公司CODE")
    private String companyCode;

    @ApiModelProperty(value = "欠款金额")
    @StrategyField(dataSource = StrategySource.NONE, name = "欠款金额", symbol = StrategySymbol.RANGE)
    private BigDecimal overdueAmount;

    @ApiModelProperty(value = "逾期期数")
    @StrategyField(dataSource = StrategySource.NONE, name = "逾期期数", symbol = StrategySymbol.RANGE)
    private Integer overduePeriod;

    @ApiModelProperty(value = "逾期天数")
    @StrategyField(dataSource = StrategySource.NONE, name = "逾期天数", symbol = StrategySymbol.RANGE)
    private Integer overdueDays;

    @ApiModelProperty(value = "顾客类型")
    @StrategyField(dataSource = StrategySource.DICT, name = "顾客类型", symbol = StrategySymbol.EQUALS, key = StrategyDataKey.CUSTOMER_CATEGORY)
    private String customerCategory;

    /**
     * 这是一个后端提供下拉选数据的例子，dataSource 为DATA , symbol 为 EQUALS
     */
    @ApiModelProperty(value = "批次号")
    private String batchNumber;

    /**
     * 地区的例子
     */
    @ApiModelProperty(value = "地区")
    private String area;

    @ApiModelProperty(value = "永久催收员")
    private Long currentCollectorId;

    @ApiModelProperty(value = "是否命中")
    private boolean hint;


}
