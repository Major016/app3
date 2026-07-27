package cn.caijiajia.collectionchannel.dto.req.loan;

import cn.caijiajia.collectionchannel.dto.req.BaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 订单
 *
 * @author shijianpeng
 */
@ApiModel("订单请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class LoanReq extends BaseReq {
    private static final long serialVersionUID = 838642711021887046L;
    @ApiModelProperty("uid")
    @NotBlank
    private String uid;
    @ApiModelProperty("欠款订单号")
    @NotEmpty
    private List<String> loanNoList;
}
