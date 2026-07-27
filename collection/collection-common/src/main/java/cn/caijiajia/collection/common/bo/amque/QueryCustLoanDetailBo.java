package cn.caijiajia.collection.common.bo.amque;

import cn.caijiajia.collection.common.serialzer.BankCardNewSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueryCustLoanDetailBo {

    @ApiModelProperty("订单号")
    public String loanInfoCode;

    @ApiModelProperty("账户号")
    public String accountNo;

    @ApiModelProperty("订单状态")
    public String status;

    @ApiModelProperty("订单创建日期")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    public Date createdAt;

    @ApiModelProperty("借款金额")
    public BigDecimal orderAmount;

    @ApiModelProperty("逾期日期")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    public Date exceedDate;

    @ApiModelProperty("逾期天数")
    public Integer overduePeriod;

    @ApiModelProperty("逾期金额")
    public BigDecimal exceedSum;

    @ApiModelProperty("逾期本金")
    public BigDecimal overduePrincipal;

    @ApiModelProperty("逾期手续费")
    public BigDecimal exceedFee;

    @ApiModelProperty("逾期违约金")
    public BigDecimal exceedLatteFee;

    @ApiModelProperty("逾期利息")
    public BigDecimal overdueInst;

    @ApiModelProperty("逾期服务费")
    public BigDecimal cshNowFee;

    @ApiModelProperty("逾期+未抛")
    public BigDecimal actualAmount;

    @ApiModelProperty("最近一次缴款日期")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    public Date lastRepayDate;

    @ApiModelProperty("资金渠道代码")
    public String fundSource;

    @ApiModelProperty("卡银行名称")
    public String loanCardBank;

    @ApiModelProperty("放款卡卡号")
    @JSONField(serializeUsing = BankCardNewSerializer.class)
    public String loanCardNo;

    @ApiModelProperty("订单类型")
    public String productName;

}
