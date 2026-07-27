package cn.caijiajia.aresplus.dto.resp.notary;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class QueryRepayPlanResponse {

    @ApiModelProperty("序号")
    private Integer serialNo;

    @ApiModelProperty("还款时间")
    private String repayDate;

    @ApiModelProperty("还款金额")
    private BigDecimal repayAmount;

}
