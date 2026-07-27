package cn.fintecher.fplms.service.model.response;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/5 20:01
 * @Description:
 */
@Data
public class TryRunAllotDataSource {

    @ApiModelProperty("用户ID")
    @ExcelProperty(value = "用户ID",index = 0)
    private String uid;

    @ApiModelProperty("客户号")
    @ExcelProperty(value = "客户号",index = 1)
    private String customerNo;

    @ApiModelProperty("规则码Code")
    @ExcelProperty(value = "规则码Code",index = 2)
    private String ruleCode;

    @ApiModelProperty("决策码")
    @ExcelProperty(value = "决策码",index = 3)
    private String strategyCode;

    @ApiModelProperty("短信模版")
    @ExcelProperty(value = "短信模版",index = 4)
    private String smsTemplate;

    @ApiModelProperty("律师函模版")
    @ExcelProperty(value = "律师函模版",index = 5)
    private String lawTemplate;

    @ApiModelProperty("停催状态")
    @ExcelProperty(value = "停催状态",index = 6)
    private String stopCollectionStatus;

    @ApiModelProperty("客户逾期总金额")
    @ExcelProperty(value = "客户逾期总金额",index = 7)
    private BigDecimal totalOverdueAmount;

    @ApiModelProperty("客户欠款总金额")
    @ExcelProperty(value = "客户欠款总金额",index = 8)
    private BigDecimal totalUnpaidAmount;

    @ApiModelProperty("客户欠款总本金")
    @ExcelProperty(value = "客户欠款总本金",index = 9)
    private BigDecimal totalUnpaidPrincipal;


}
