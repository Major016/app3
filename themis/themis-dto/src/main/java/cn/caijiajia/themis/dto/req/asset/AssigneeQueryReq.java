package cn.caijiajia.themis.dto.req.asset;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 订单受让方信息查询请求
 */
@Data
public class AssigneeQueryReq {

    /**
     * 订单号（必填）
     * 例如：ORD202602280001
     */
    @NotBlank(message = "订单号不能为空")
    @ApiModelProperty(value = "订单号", required = true)
    private String orderNo;
}
