package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.Valid;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * The type Consult repayment add req.
 *
 * @author andone1024
 */
@Data
@ApiModel(value = "LawCaseConsultAddReq",description = "协商还款新增请求参数")
public class ConsultRepaymentAddReq {


    @ApiModelProperty("订单号")
    @NotBlank(message = "订单号不能为空")
    private String orderNo;

    @ApiModelProperty("协商还款金额")
    @NotNull(message = "协商还款金额不能为空")
    private BigDecimal consultTotalAmt;

    @ApiModelProperty("减免金额")
    @NotNull(message = "减免金额不能为空")
    private BigDecimal exemptionAmt;

    @ApiModelProperty("协商日期")
    @NotNull(message = "协商日期不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date consultDate;

    @ApiModelProperty("协商还款金额占本金比例")
    @NotNull(message = "协商还款金额占本金比例不能为空")
    private BigDecimal consultAmtProportion;

    @ApiModelProperty("协商期数")
    @NotNull(message = "协商期数不能为空")
    private Integer consultPeriods;

    @ApiModelProperty("首期还款日")
    @NotNull(message = "首期还款日不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date firstRepayDate;

    @ApiModelProperty("分期列表")
    @NotEmpty(message = "分期列表信息不能为空")
    @Valid
    private List<StageInfo> stageInfos;


    /**
     * The type Stage info.
     */
    @Data
     public static class StageInfo {

         @ApiModelProperty("期数")
         @NotNull(message = "期数不能为空")
         @Min(value = 1)
         @Max(value = 60)
         private Integer consultPeriods;

         @ApiModelProperty("协商还款日")
         @DateTimeFormat(pattern = "yyyy-MM-dd")
         @NotNull(message = "协商还款日不能为空")
         private Date consultRepayDate;

         @ApiModelProperty("应还金额")
         @NotNull(message = "应还金额不能为空")
         private BigDecimal consultAmt;

    }

}
