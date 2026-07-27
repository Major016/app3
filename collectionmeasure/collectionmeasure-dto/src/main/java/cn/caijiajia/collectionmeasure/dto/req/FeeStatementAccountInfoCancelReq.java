package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 对账单作废
 */
@Data
public class FeeStatementAccountInfoCancelReq {

    @ApiModelProperty("对账单编号")
    @NotNull(message = "对账单编号不能为空")
    private String statementAccountCode;
}
