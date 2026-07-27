package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.model.strategy.StrategyDataKey;
import cn.fintecher.fplms.common.model.strategy.StrategyField;
import cn.fintecher.fplms.common.model.strategy.StrategySource;
import cn.fintecher.fplms.common.model.strategy.StrategySymbol;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @program: fplms-server
 * @description: 用作新增实体ID策略时条件的下拉框
 * @author: chengyuanbo
 * @create: 2020/12/22 13:56
 */
@Data
public class EntityStrategyConditionData {

    @StrategyField(dataSource = StrategySource.NONE, name = "产品号", symbol = StrategySymbol.EQUALS)
    @ApiModelProperty(value = "产品号")
    private String productNo;

    @StrategyField(dataSource = StrategySource.NONE, name = "逾期阶段", symbol = StrategySymbol.RANGE)
    @ApiModelProperty(value = "逾期阶段")
    private String overduePeriod;

    @StrategyField(dataSource = StrategySource.DATA, name = "CT", symbol = StrategySymbol.CONTAIN_EQUALS, key = StrategyDataKey.CT)
    @ApiModelProperty(value = "CT")
    private String CT;

    @StrategyField(dataSource = StrategySource.DATA, name = "AT", symbol = StrategySymbol.CONTAIN_EQUALS, key = StrategyDataKey.AT)
    @ApiModelProperty(value = "AT")
    private String AT;

    @StrategyField(dataSource = StrategySource.NONE, name = "逾期金额", symbol = StrategySymbol.RANGE)
    @ApiModelProperty(value = "逾期金额")
    private BigDecimal overdueAmount;

    @StrategyField(dataSource = StrategySource.NONE, name = "总剩余金额", symbol = StrategySymbol.RANGE)
    @ApiModelProperty(value = "总剩余金额")
    private BigDecimal caseMoney;

}
