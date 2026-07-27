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
public class QueryCustLoanDetailReq {

    @ApiModelProperty("客户id")
    private String custId;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("用户名")
    private String userName;

    @ApiModelProperty("分页条数")
    private Integer pageSize;

    @ApiModelProperty("分页页码")
    private Integer pageNum;

}
