package cn.fintecher.fplms.common.model.response;

import lombok.Data;


@Data
public class LoanBnpResponse {
    private String bnpType;
    private String bnpName;
    private Integer schdTotAmt;
    private Integer refundAmt;
    private Integer paidAmt;
    private Integer unpaidAmt;
    private Integer adjAmt;
    private Integer couponAmt;
    private Integer wavAmt;
    private Integer schdTotRebateAmt;
    private Integer leftRebateAmt;
    private Integer rebatedAmt;
    private Integer origSchdAmt;
}
