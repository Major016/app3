package cn.caijiajia.themis.dto.req.asset;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 资产包更新APP还款支持开关请求
 *
 * @author claude
 */
@Data
@ApiModel(value = "AssetBatchUpdateSupportAppRepayReq", description = "资产包更新APP还款支持开关请求")
public class AssetBatchUpdateSupportAppRepayReq {

    /**
     * 资产包批次号
     */
    @ApiModelProperty(value = "资产包批次号", example = "BATCH001", required = true)
    @NotNull(message = "资产包批次号不能为空")
    private String batchNo;

    /**
     * 是否支持APP还款
     * 1-支持, 0-不支持
     */
    @ApiModelProperty(value = "是否支持APP还款: 1-支持, 0-不支持", example = "1", required = true)
    @NotNull(message = "是否支持APP还款不能为空")
    private Integer supportAppRepay;
}
