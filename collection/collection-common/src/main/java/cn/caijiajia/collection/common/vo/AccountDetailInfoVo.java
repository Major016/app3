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
        description = "账户信息"
)
public class AccountDetailInfoVo {

    @ApiModelProperty("账户类型")
    private String businessType; // 账户类型
    @ApiModelProperty("账户号")
    private String accountNo; // 账户号
    @ApiModelProperty("授信额度--元")
    private String creditLimit; // 授信额度--元
    @ApiModelProperty("可用额度--元")
    private String availableLimit; // 可用额度--元
    @ApiModelProperty("欠款总金额")
    private String totalArrears; // 欠款总金额
    @ApiModelProperty("本金欠款")
    private String principalArrears; // 本金欠款
    @ApiModelProperty("手续费欠款")
    private String feeArrears; // 手续费欠款
    @ApiModelProperty("担保费欠款")
    private String guaranteedArrears; // 担保费欠款
    @ApiModelProperty("违约金欠款")
    private String liquidatedArrears; // 违约金欠款
    @ApiModelProperty("罚息欠款")
    private String fineArrears; // 罚息欠款
    @ApiModelProperty("账户建立日期")
    private Long createdAt; // 账户建立日期
    @ApiModelProperty("在借订单数量")
    private int lendOrderSize; // 在借订单数量

}
