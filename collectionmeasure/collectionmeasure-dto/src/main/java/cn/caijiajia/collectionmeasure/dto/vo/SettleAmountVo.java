package cn.caijiajia.collectionmeasure.dto.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 结算金额
 * @author qiumingli
 */
@Data
public class SettleAmountVo {
    @ApiModelProperty("结算金额")
    private Long settleAmount;
    @ApiModelProperty("对账单金额")
    private Long statementAmount;
    @ApiModelProperty("计提金额")
    private Long accrualAmount;
    @ApiModelProperty("批次号")
    private String BatchNo;
    @ApiModelProperty("供应商编码")
    private String supplierCode;
    @ApiModelProperty("业务事项")
    private String businessItem;
}
