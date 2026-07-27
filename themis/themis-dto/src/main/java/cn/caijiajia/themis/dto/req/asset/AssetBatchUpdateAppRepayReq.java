package cn.caijiajia.themis.dto.req.asset;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 资产包APP还款开关更新请求
 */
@Data
public class AssetBatchUpdateAppRepayReq {

    /**
     * 资产包ID（必填）
     */
    @NotNull(message = "资产包ID不能为空")
    @ApiModelProperty(value = "资产包ID", required = true, example = "1")
    private Long id;

    /**
     * 是否支持APP还款（必填）
     * 取值：0-不支持，1-支持
     */
    @NotNull(message = "APP还款开关不能为空")
    @ApiModelProperty(value = "是否支持APP还款：0-不支持，1-支持", required = true, example = "1")
    private Integer supportAppRepay;
}
