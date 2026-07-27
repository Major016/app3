package cn.caijiajia.collectionchannel.dto.req.loan;

import cn.caijiajia.collectionchannel.dto.req.BaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 订单分期
 *
 * @author shijianpeng
 */
@ApiModel("订单分期请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class LoanStageReq extends BaseReq {
    private static final long serialVersionUID = 5561540284613651363L;
    @ApiModelProperty("uid")
    @NotBlank
    private String uid;
    @ApiModelProperty("欠款订单号")
    @NotBlank
    private String loanNo;
}
