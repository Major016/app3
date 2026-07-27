package cn.caijiajia.collectionchannel.dto.resp.caseInfo;

import cn.caijiajia.collectionchannel.dto.resp.BaseResp;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * The type Plc outsource customer info resp.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PlcOutsourceCustomerInfoResp extends BaseResp {

    private static final long serialVersionUID = -5080963107677342216L;
    private Long id;

    private String batchNo;

    private Integer handCount;


    private String uid;

    private String customerNo;

    private String name;

    private String mobile;

    private String identificationNo;

    private Integer exceedQuantity;

    private Date firstLoanAt;

    private Integer exceedDay;

    private Integer creditLimit;

    private Integer amount;

    private Integer allExceedAmount;

    private Integer maxExceedStage;

    private String exceedStatus;

    private Integer exceedAmount;

    private String closeName;

    private String closeMobile;

    private String commonName;

    private String commonMobile;

    private String companyName;

    private String identAddress;

    private String creditCardNo;

    private Integer deletedFlag;

    private String createdBy;

    private String updatedBy;

    private String deletedBy;

    private Date createdAt;

    private Date updatedAt;

    private Date deletedAt;

    private String special;

    private String complainPoint;

    private Integer principal;

    private String customerIdentification;

    private Integer exceedPrincipal;

    private Integer unpaidAmount;

    private String complaint;

    private String custTags;

    /**
     * The Order info list.
     */
    List<OutsourceFtpOrderInfoResp> orderInfoList;

}


