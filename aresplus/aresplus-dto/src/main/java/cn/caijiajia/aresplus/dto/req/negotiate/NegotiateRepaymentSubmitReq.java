package cn.caijiajia.aresplus.dto.req.negotiate;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentSubmitReq implements Serializable {
    private static final long serialVersionUID = 4291698278810455081L;
    @ApiModelProperty(value = "订单号")
    @NotBlank
    private String orderNo;
    @ApiModelProperty(value = "客户号")
    @NotBlank
    private String caseNumber;
    @ApiModelProperty(value = "剩余应还金额:单位元")
    @NotNull
    private BigDecimal leftAmount;
    @ApiModelProperty(value = "协商还款金额")
    @NotNull
    private BigDecimal negotiateAmount;
    @ApiModelProperty(value = "减免金额")
    @NotNull
    private BigDecimal deductAmount;
    @ApiModelProperty(value = "协商还款期数")
    @NotNull
    private Integer stageNo;
    @ApiModelProperty(value = "首次还款日期")
    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date firstRepaymentDate;
    @ApiModelProperty(value = "还款计划列表")
    private List<NegotiateRepaymentOrderPlanReq> orderPlans;
    @ApiModelProperty(value = "备注")
    private String remark;
    @ApiModelProperty(value = "文件")
    private List<Long> fileIds;
    @ApiModelProperty(value = "赋强公证标识")
    @NotNull
    private Boolean notaryChooseFlag;
}
