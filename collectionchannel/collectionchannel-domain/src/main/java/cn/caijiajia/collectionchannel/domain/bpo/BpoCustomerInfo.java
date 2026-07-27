package cn.caijiajia.collectionchannel.domain.bpo;

import lombok.*;

/**
 * Bpo客户信息
 *
 * @author shijianpeng
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BpoCustomerInfo extends BpoExcelRowData {
    private static final long serialVersionUID = -7263776004528563277L;
    /**
     *
     */
    private String channelCustomerNumber;
    /**
     *
     */
    private String channelUid;
    /**
     *
     */
    private String customerName;
    /**
     *
     */
    private String customerSex;
    /**
     *
     */
    private String customerAge;
    /**
     *
     */
    private String companyName;
    /**
     *
     */
    private String idNumber;
    /**
     *
     */
    private String idAddress;
    /**
     *
     */
    private String customerAddress;
    /**
     *
     */
    private String defaultDeductBankName;
    /**
     *
     */
    private String defaultDeductCardNo;
    /**
     *
     */
    private String registerMobile;
    /**
     *
     */
    private String historyRegisterMobile;
    /**
     *
     */
    private String contactNameFirst;
    /**
     *
     */
    private String contactNumberFirst;
    /**
     *
     */
    private String contactNameSecond;
    /**
     *
     */
    private String contactNumberSecond;
    /**
     *
     */
    private String contactNameThird;
    /**
     *
     */
    private String contactNumberThird;
    /**
     *
     */
    private String contactNameForth;
    /**
     *
     */
    private String contactNumberForth;
    /**
     *
     */
    private String extendInfo;
}

