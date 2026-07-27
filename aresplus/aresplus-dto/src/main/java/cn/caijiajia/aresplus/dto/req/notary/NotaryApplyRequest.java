package cn.caijiajia.aresplus.dto.req.notary;

import cn.caijiajia.aresplus.dto.model.NotaryContractModel;
import cn.caijiajia.aresplus.dto.model.NotaryOrderModel;
import cn.caijiajia.aresplus.dto.model.NotaryStopCallModel;
import cn.caijiajia.aresplus.dto.resp.notary.RepayPlantResponse;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 诉讼申请请求类
 * @author liuyafei
 */
@Data
public class NotaryApplyRequest{

    @ApiModelProperty(value = "业务场景")
    private String businessScene;

    @ApiModelProperty(value = "业务模式")
    private String businessMode;

    @ApiModelProperty(value = "客户编号")
    private String caseNumber;

    @ApiModelProperty(value = "订单信息")
    private NotaryOrderModel orderInfo;

    @ApiModelProperty(value = "协议列表")
    private List<NotaryContractModel> contractList;

    @ApiModelProperty(value = "停催信息")
    private NotaryStopCallModel stopCallInfo;


    @ApiModelProperty(value = "还款列表")
    private List<RepayPlantResponse> repaymentList;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "操作人")
    private Long operId;

    @ApiModelProperty(value = "展期金额")
    private BigDecimal negotiateAmount;

    @ApiModelProperty(value = "uid")
    private String uid;

    @ApiModelProperty(value = "订单")
    private LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2;

    @ApiModelProperty(value = "租户")
    private String tenantCode;
}
