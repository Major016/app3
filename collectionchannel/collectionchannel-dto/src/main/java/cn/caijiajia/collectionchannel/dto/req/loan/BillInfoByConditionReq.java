package cn.caijiajia.collectionchannel.dto.req.loan;

import cn.caijiajia.collectionchannel.dto.req.BaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * The type Bill info by condition req.
 */
@ApiModel("账单查询")
@Data
@EqualsAndHashCode(callSuper = true)
public class BillInfoByConditionReq extends BaseReq {
    private static final long serialVersionUID = 5561540284613651363L;

    @ApiModelProperty("订单号")
    private List<String> loanNos;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("状态")
    private List<String> status;

    @ApiModelProperty("数据维度L|借据明细T|期供明细")
    private String range;
}
