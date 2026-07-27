package cn.caijiajia.collection.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryCustPhoneDetailReq {

    @ApiModelProperty("客户id")
    private String custId;

    @ApiModelProperty("uid")
    private String uid;

}
