package cn.caijiajia.collectionchannel.dto.req.deduct;

import cn.caijiajia.collectionchannel.dto.req.BaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import java.util.Date;
import java.util.List;

/**
 * 人工单个用户扣款-扣款试算请求
 *
 * @author shijianpeng
 */
@ApiModel("人工单个用户扣款-扣款试算请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class DeductSingleManualTrialReq extends BaseReq {
    private static final long serialVersionUID = -2946844149803598790L;
    @ApiModelProperty(value = "客户Uid")
    @NotBlank
    private String uid;
    @ApiModelProperty(value = "客户号")
    private String caseNumber;
    @ApiModelProperty(value = "订单")
    private List<DeductLoanReq> loans;
    @ApiModelProperty(value = "扣款日期")
    private Date deductDate;
}
