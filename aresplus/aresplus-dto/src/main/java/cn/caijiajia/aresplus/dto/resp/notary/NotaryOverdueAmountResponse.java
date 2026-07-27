package cn.caijiajia.aresplus.dto.resp.notary;

import cn.caijiajia.aresplus.dto.model.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 公证逾期金额返回类
 * @author liuyafei
 */
@Data
public class NotaryOverdueAmountResponse extends NotaryOverdueAmountModel {

    @ApiModelProperty(value = "订单信息")
    private NotaryOrderModel notaryOrderModel;

    @ApiModelProperty(value = "停催信息")
    private NotaryStopCallModel stopCallInfo;

    @ApiModelProperty(value = "协商还款信息")
    private NotaryNegotiateRepaymentModel negotiateRepayment;


    @ApiModelProperty(value = "还款列表")
    private List<RepayPlantResponse> repaymentList;

    @ApiModelProperty(value = "业务场景")
    private String businessScene;
    @ApiModelProperty(value = "发起理由")
    private String remark;

    @ApiModelProperty(value = "减免信息")
    private NotaryReductionModel notaryReductionModel;
}
