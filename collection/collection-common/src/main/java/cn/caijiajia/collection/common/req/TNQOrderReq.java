package cn.caijiajia.collection.common.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2024/3/12
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "客户在催订单交易流水查询条件")
public class TNQOrderReq {

    @ApiModelProperty(value = "客户编号")
    private String uid;

    @ApiModelProperty(value = "订单类型")
    private List<String> orderType;

    @ApiModelProperty(value = "订单类型")
    private List<String> orderStatus;

}
