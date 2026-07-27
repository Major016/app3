package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**  返回的订单号
 * @Author: chenyuhu
 * @Date: 2021/6/1 14:29
 * @Description:
 */
@Data
public class OrderNoResponse {

    @ApiModelProperty("订单号")
    private String orderNo;
}
