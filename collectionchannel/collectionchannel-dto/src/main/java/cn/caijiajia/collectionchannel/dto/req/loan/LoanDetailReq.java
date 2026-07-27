package cn.caijiajia.collectionchannel.dto.req.loan;

import cn.caijiajia.collectionchannel.dto.req.BaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 订单请求
 *
 * @author shijianpeng
 */
@ApiModel("订单请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class LoanDetailReq extends BaseReq {
    private static final long serialVersionUID = 7510488492973540693L;
    @ApiModelProperty("欠款订单号")
    @NotEmpty
    private List<String> loanNoList;
}
