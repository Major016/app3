package cn.caijiajia.collection.common.bo.amque;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AmqueTCustomerPhoneInfoBo {

    @ApiModelProperty("手机号")
    private String phoneNumber;

    @ApiModelProperty("联系人姓名")
    private String name;

    @ApiModelProperty("客户关系")
    private String relationship;

    @ApiModelProperty("号码类型")
    private String phoneType;


}
