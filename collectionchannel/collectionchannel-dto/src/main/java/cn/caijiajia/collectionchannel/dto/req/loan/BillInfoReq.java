package cn.caijiajia.collectionchannel.dto.req.loan;

import cn.caijiajia.collectionchannel.dto.req.BaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 订单分期
 *
 * @author shijianpeng
 */
@ApiModel("账单查询")
@Data
@EqualsAndHashCode(callSuper = true)
public class BillInfoReq extends BaseReq {
    private static final long serialVersionUID = 5561540284613651363L;

    @ApiModelProperty("订单号")
    @NotNull
    private List<String> loanNos;
}
