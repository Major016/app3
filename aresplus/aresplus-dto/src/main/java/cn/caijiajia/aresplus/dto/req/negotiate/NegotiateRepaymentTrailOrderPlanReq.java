package cn.caijiajia.aresplus.dto.req.negotiate;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentTrailOrderPlanReq implements Serializable {
    private static final long serialVersionUID = -7107252063458020185L;
    @ApiModelProperty(value = "客户号")
    @NotBlank
    private String caseNumber;
    @ApiModelProperty(value = "订单号")
    @NotBlank
    private String orderNo;
    @ApiModelProperty(value = "协商还款金额")
    @NotNull
    private BigDecimal negotiateAmount;
    @ApiModelProperty(value = "协商还款期数")
    @NotNull
    private Integer negotiateStage;
    @ApiModelProperty(value = "首次还款日期")
    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date firstRepaymentDate;
}
