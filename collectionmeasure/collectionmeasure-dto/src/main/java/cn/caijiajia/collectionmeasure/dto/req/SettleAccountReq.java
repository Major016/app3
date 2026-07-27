package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 结算单
 * @author qiumingli
 */
@Data
public class SettleAccountReq {
    @ApiModelProperty("结算单号")
    @NotBlank
    private String settleAccountCode;

    @ApiModelProperty("供应商编码")
    @NotBlank
    private String supplierCode;

    @ApiModelProperty("对账单批次")
    @NotBlank
    private String batchNo;

    @ApiModelProperty("关联业务事项")
    @NotBlank
    private String businessItem;
}
