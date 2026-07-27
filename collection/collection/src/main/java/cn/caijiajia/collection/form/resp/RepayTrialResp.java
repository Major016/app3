package cn.caijiajia.collection.form.resp;

import cn.caijiajia.collection.form.CommonResult;

/**
 * Created by xuhualong on 2017/2/22.
 */
public class RepayTrialResp extends CommonResult{
    private Integer amount;
    private Integer fee;
    private Integer lateFee;
    private Integer principal;
    private String trailDate;

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public Integer getFee() {
        return fee;
    }

    public void setFee(Integer fee) {
        this.fee = fee;
    }

    public Integer getLateFee() {
        return lateFee;
    }

    public void setLateFee(Integer lateFee) {
        this.lateFee = lateFee;
    }

    public Integer getPrincipal() {
        return principal;
    }

    public void setPrincipal(Integer principal) {
        this.principal = principal;
    }

    public String getTrailDate() {
        return trailDate;
    }

    public void setTrailDate(String trailDate) {
        this.trailDate = trailDate;
    }
}
