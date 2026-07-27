package cn.caijiajia.collection.common.resp.amque;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueryPhoneNumberResp {

    @ApiModelProperty("联系方式")
    private String phoneNumber;

    @ApiModelProperty("姓名")
    private String name;

    @ApiModelProperty("客户关系")
    private String relationship;

    @ApiModelProperty("号码类型")
    private String phoneType;
}
