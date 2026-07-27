package cn.fintecher.fplms.common.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author: qijigui
 * @Date: 2018-10-31 11:32
 * @Description: 客户房产信息
 */
@Data
public class PersonalHouseResponse {

    @ApiModelProperty("房屋购置价")
    private BigDecimal housePurchasePrice;

    @ApiModelProperty("房屋评估价")
    private BigDecimal houseEvaluatePrice;

    @ApiModelProperty("首付金额")
    private BigDecimal downPayment;

    @ApiModelProperty("房贷余额")
    private BigDecimal loanBalance;

    @ApiModelProperty("房贷总期数")
    private Integer houseLoanPeriod;

    @ApiModelProperty("房贷已还款期数")
    private Integer repayPeriod;

    @ApiModelProperty("房贷月均还款额")
    private BigDecimal monthRepayment;

    @ApiModelProperty(value = "其他房产地址1")
    private String otherHouseAddr1;

    @ApiModelProperty(value = "其他房产地址2")
    private String otherHouseAddr2;

    @ApiModelProperty(value = "其他房产地址3")
    private String otherHouseAddr3;

    @ApiModelProperty(value = "其他房产地址4")
    private String otherHouseAddr4;

}
