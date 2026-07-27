package cn.caijiajia.collection.bo;

import lombok.Data;

/**
 * Created by xuhualong on 2017/3/28.
 */
@Data
public class CustomerInfo {
    private String customerNo;
    private String name;
    private String identificationNo;
    private String mobile;
    private String defaultDebitCardId;
    private String defaultDebitCardNo;
    private String uid;
    private Integer leftPrincipal;
    private Integer leftFee;
    private Integer leftLateFee;
    private Integer leftInterest;
    private Integer leftAmount;
}