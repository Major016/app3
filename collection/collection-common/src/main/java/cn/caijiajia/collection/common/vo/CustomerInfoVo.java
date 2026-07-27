package cn.caijiajia.collection.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(
        description = "用户信息"
)
public class CustomerInfoVo {
    @ApiModelProperty("客户号")
    private String customerNo; // 客户号
    @ApiModelProperty("授信额度")
    private String creditLimit; // 授信额度
    @ApiModelProperty("可用额度")
    private String availableLimit; // 可用额度
    @ApiModelProperty("在借订单数量")
    private int lendOrderSize; // 在借订单数量
}
