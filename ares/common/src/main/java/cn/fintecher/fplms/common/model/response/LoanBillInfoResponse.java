package cn.fintecher.fplms.common.model.response;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class LoanBillInfoResponse {
    private String billNo;
    // 逾期总额
    private BigDecimal overDueAmt;
    // 逾期本金
    private BigDecimal overDuePrin;
    // 逾期罚息
    private BigDecimal overDuePen;
    // 逾期利息
    private BigDecimal overDueInt;
    // 违约金
    private BigDecimal overDueLateFee;
    // 担保费
    private BigDecimal overDueGuranteeFee;
    // 贷款余额
    private BigDecimal currBal;
    // 期数详情
    private List<LoanTermResponse> termList;
    //放款时间
    private Date withdrawDate;

    private String exceedStatus;


}
