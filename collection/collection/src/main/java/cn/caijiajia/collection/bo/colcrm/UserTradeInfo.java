package cn.caijiajia.collection.bo.colcrm;


import cn.caijiajia.customersystem.common.constant.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;

public class UserTradeInfo {
    private String orderNo;//订单号 loan.stageOrder

    private String businessType;//交易类型 stageOrder

    private Integer stage;//交易期数 stageOrder

    private String bankName;//银行名称,cardBo

    private String cardType;//卡片类型,cardBo

    private String cardNo;//卡号,cardBo

    private String principle;//金额 stageOrder

    private String updatedAt;

    private String createdAt;

    private String thirdPartyResult;//第三方交易信息 payment.trans_log

    private String transResult;//用户显示交易信息 payment.trans_log

    private String bank;//放款银行 stageOrder

    private String merchSerial;//银行放款流水号 payment.trans_log

    private String result;

    private String transLogId;

    private String channel;

    private String deductType;

    @Setter
    @Getter
    private String uid;
    @Setter
    @Getter
    private String productType;

    private DecimalFormat df = new DecimalFormat(",##0.00");
    private SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public void transfer(StageOrder stageOrder) {
        this.orderNo = stageOrder.getOrderNo();
        String businessType = stageOrder.getBusinessType();
        final BusinessTypeEnum businessTypeEnum = BusinessTypeEnum.safeValueOf(businessType);
        this.businessType= BusinessTypeEnum.descriptionFrom(businessTypeEnum);
        this.productType= BusinessTypeEnum.productNameFrom(businessTypeEnum);
        this.stage = stageOrder.getStage();
        this.principle = df.format(stageOrder.getPrinciple().floatValue() / 100);
        this.bank = BankEnum.valueOf(stageOrder.getBank()).getBankName();
        this.createdAt = simpleDateFormat.format(stageOrder.getCreatedAt());
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getPrinciple() {
        return principle;
    }

    public void setPrinciple(String principle) {
        this.principle = principle;
    }

    public Integer getStage() {
        return stage;
    }

    public void setStage(Integer stage) {
        this.stage = stage;
    }

    public void setThirdPartyResult(String thirdPartyResult) {
        this.thirdPartyResult = thirdPartyResult;
    }

    public String getThirdPartyResult() {
        return thirdPartyResult;
    }

    public void setTransResult(String transResult) {
        this.transResult = transResult;
    }

    public String getTransResult() {
        return transResult;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getBank() {
        return bank;
    }

    public void setBank(String bank) {
        this.bank = bank;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getCardType() {
        return cardType;
    }

    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    public String getCardNo() {
        return cardNo;
    }

    public void setCardNo(String cardNo) {
        this.cardNo = cardNo;
    }

    public String getMerchSerial() {
        return merchSerial;
    }

    public void setMerchSerial(String merchSerial) {
        this.merchSerial = merchSerial;
    }

    public String getTransLogId() {
        return transLogId;
    }

    public void setTransLogId(String transLogId) {
        this.transLogId = transLogId;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getDeductType() {
        return deductType;
    }

    public void setDeductType(String deductType) {
        this.deductType = deductType;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }
}
