package cn.caijiajia.collectionchannel.dto.resp.caseInfo;

import lombok.*;

import java.io.Serializable;
import java.util.Date;

/**
 * The type Outsource ftp order info resp.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OutsourceFtpOrderInfoResp implements Serializable {

    private static final long serialVersionUID = -3573374003822038396L;
    private Long id;

    private String batchNo;

    private String uid;

    private String customerNo;

    private String orderNo;

    private Integer amount;

    private Integer principal;

    private Integer allExceedAmount;

    private Integer maxExceedStage;

    private String exceedStatus;

    private Integer exceedAmount;

    private String isDelevery;

    private String createdBy;

    private String updatedBy;

    private String deletedBy;

    private Date createdAt;

    private Date updatedAt;

    private Date deletedAt;

    private Integer deletedFlag;

    private Integer overDuePrin;

    private Integer interest;

    private Integer guaranteeFee;
    /**
     * 资产管理咨询费
     */
    private Integer amcFee;

    private Integer overDueLateFee;

    private Integer overDueInt;

    private Integer loanListLoanTerm;

    private Date loanListWithdrawDate;

    private Integer overDueDays;

    private String loanListBank;

    private String channel;

    private Integer exceedPrincipal;

    private Integer unpaidAmount;

    private Integer exceedStage;

}
