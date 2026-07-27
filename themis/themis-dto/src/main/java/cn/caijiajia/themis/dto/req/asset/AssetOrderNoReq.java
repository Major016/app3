package cn.caijiajia.themis.dto.req.asset;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * AssetOrderNoReq
 * @author shijianpeng
 */
@Data
@ApiModel(value = "AssetOrderNoReq", description = "资处订单请求")
public class AssetOrderNoReq {
    @ApiModelProperty("订单号")
    @NotBlank(message = "订单号不为空")
    private String orderNo;
}
