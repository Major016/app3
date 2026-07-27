package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class AccrualReq {

    @ApiModelProperty("对账单编号")
    @NotBlank(message = "对账单编号不能为空")
    private String statementAccountCode;

    @ApiModelProperty("计提金额")
    @NotBlank(message = "计提金额不能为空")
    private String accrualAmount;

    @ApiModelProperty("供应商编码")
    private String supplierCode;

    @ApiModelProperty("对账单批次")
    private String batchNo;

    @ApiModelProperty("关联业务事项")
    private String businessItem;
}
