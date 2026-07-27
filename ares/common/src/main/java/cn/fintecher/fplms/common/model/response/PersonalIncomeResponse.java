package cn.fintecher.fplms.common.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author: qijigui
 * @Date: 2018-10-31 11:38
 * @Description: 客户收支状况
 */
@Data
public class PersonalIncomeResponse {

    @ApiModelProperty("月均薪资(税后)")
    private BigDecimal monthSalary;

    @ApiModelProperty("公积金缴存单位")
    private String payCompany;

    @ApiModelProperty("缴存基数")
    private BigDecimal payBase;

    @ApiModelProperty("公积金个人缴存额度")
    private BigDecimal personalPayLimit;


    @ApiModelProperty("个人社保月均缴存额度")
    private BigDecimal socialPayLimit;

    @ApiModelProperty("社保缴存比例")
    private BigDecimal payProportion;

    @ApiModelProperty("月固定补助")
    private BigDecimal monthSubsidy;

    @ApiModelProperty("年收入")
    private BigDecimal annualIncome;

    @ApiModelProperty("家庭月收入")
    private BigDecimal familyMonthIncome;

    @ApiModelProperty("每月租房/房贷费用")
    private BigDecimal houseMonthCost;

}
