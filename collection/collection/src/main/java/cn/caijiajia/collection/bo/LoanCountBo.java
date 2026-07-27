package cn.caijiajia.collection.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 * @author changyong
 * @date 2018/10/29 | 下午7:53
 *
 * @Description
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class LoanCountBo {

    @ApiModelProperty("用户编号")
    private String uid;

    @ApiModelProperty("借款总额")
    private int totalAmount;

    @ApiModelProperty("已入账本金")
    private int alreadyInPrincipal;

    @ApiModelProperty("已入账手续费")
    private int alreadyInFee;

    @ApiModelProperty("已入账担保费")
    private int alreadyInWarrantyFee;

    @ApiModelProperty("已出账本金")
    private int alreadyOutPrincipal;

    @ApiModelProperty("已出账手续费")
    private int alreadyOutFee;

    @ApiModelProperty("已出账担保费")
    private int alreadyOutWarrantyFee;

}
