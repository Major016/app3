package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;


/**
 * The type Repayment record edit req.
 *
 * @author andone1024
 */
@Data
@ApiModel(value = "RepaymentRecordEditReq",description = "还款流水修改")
public class RepaymentRecordEditReq {

    @ApiModelProperty("流水号")
    @NotBlank(message = "repayNo不能为空")
    private String repayNo;

    @ApiModelProperty("订单号")
    @NotBlank(message = "orderNo不能为空")
    private String orderNo;

    @ApiModelProperty("还款日期")
    @NotNull(message = "repayDate不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date repayDate;

    @ApiModelProperty("还款金额")
    @NotNull(message = "repayAmt不能为空")
    private BigDecimal repayAmt;

    @ApiModelProperty("官费金额")
    @NotNull(message = "官费金额不能为空")
    private BigDecimal governmentFee;

    @ApiModelProperty("是否结清(1:是 0:否)")
    @NotBlank(message = "paidOffFlag不能为空")
    private String paidOffFlag;



}
