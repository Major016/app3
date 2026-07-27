package cn.caijiajia.collection.bo.creditcore;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 *
 * @author changyong
 * @date 2020/12/25 | 4:03 下午
 *
 * @Description:
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("资信查询请求体")
public class CreditCollectReq {

    @ApiModelProperty(value = "申请查询人账号", required = true)
    @NotNull
    String username;

    @ApiModelProperty(value = "申请查询ip地址", required = true)
    @NotNull
    String clientip;

    @ApiModelProperty(value = "用户编号", required = true)
    @NotNull
    private String uid;

    @ApiModelProperty(value = "具体供应商", required = true)
    @NotNull
    private String supplier;
}
