package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;


/**
 * The type Repayment record check req.
 *
 * @author andone1024
 */
@Data
@ApiModel(value = "RepaymentRecordCheckReq",description = "还款流水核对")
public class RepaymentRecordCheckReq {

    @ApiModelProperty("流水号集合")
    @NotEmpty(message = "repayNos不能为空")
    private List<String> repayNos;

    @ApiModelProperty("公司简称")
    //@NotBlank(message = "公司简称不能为空")
    private String companyShortName;

    @ApiModelProperty("批次总数")
    @NotNull(message = "批次总数不能为空")
    private Integer batchTotalNum;

    @ApiModelProperty("案件总数(订单数)")
    @NotNull(message = "案件总数不能为空")
    private Integer caseTotalNum;

    @ApiModelProperty("客户数")
    @NotNull(message = "客户数不能为空")
    private Integer customerTotalNum;

    @ApiModelProperty("流水条数")
    @NotNull(message = "流水条数不能为空")
    private Integer repaymentRecords;

    @ApiModelProperty("还款总额")
    @NotNull(message = "还款总额不能为空")
    private BigDecimal repayTotalAmt;

    @ApiModelProperty("核对状态（VERIFIED_FAIL-核对不通过、VERIFIED_SUCCESS-核对通过）")
    @NotBlank(message = "核对状态不能为空")
    private String status;


}
