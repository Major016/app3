package cn.caijiajia.collection.dto;

import lombok.*;

import java.util.Date;

/**
 * Created by chenjiongqiang on 2017/6/8.
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class CustomerResp {


    private Integer id;


    private String uid;


    private String customerNo;


    private String name;


    private String mobile;


    private String identificationNo;


    private Integer creditLimit;


    private String currentStatus;


    private String historyStatus;


    private String blockCode;


    private String defaultDebitCard;


    private Date debitCardUpdatedAt;


    private String defaultCreditCard;


    private Date creditCardUpdatedAt;


    private String auditMobile;


    private Date createdAt;


    private Date updatedAt;


    private Integer overflowAccount;


    private Integer cutDayOverflowAccount;

    private Integer availableLimit;

    private String defaultLendDebitCard;

}
