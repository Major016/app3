package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;



/**
 * @author sukailiang
 * @date 2023/09/08
 * description: AccountInfoReq
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountInfoReq {

    @ApiModelProperty("账户名称")
    private String name;

    @ApiModelProperty("账户类型")
    private String accountType;

    @ApiModelProperty("用途")
    private String use;

    @ApiModelProperty("开户银行")
    private String bank;

    @ApiModelProperty("总行地址")
    private String headAddress;

    @ApiModelProperty("开户分支行")
    private String branchBank;

    @ApiModelProperty("联行号")
    private String correspondentNumber;

    @ApiModelProperty("账号")
    private String account;

    @ApiModelProperty("开户省份")
    private String province;

    @ApiModelProperty("开户城市")
    private String city;

    @ApiModelProperty("省市代码")
    private String provinceCityCode;

    @ApiModelProperty("状态")
    private String status;
}
