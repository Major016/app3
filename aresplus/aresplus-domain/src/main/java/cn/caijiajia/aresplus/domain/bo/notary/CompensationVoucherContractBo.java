package cn.caijiajia.aresplus.domain.bo.notary;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 代偿凭证bo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompensationVoucherContractBo {


    /**
     * 姓名
     */
    private String name;

    /**
     * 证件号
     */
    private String idNo;

    /**
     * 借款合同编号
     */
    private String contractNo;



    /**
     * 借据号
     */
    private String billNo;

    /**
     * 放款日期
     */
    private String drawDate;
    /**
     * 约定的本金总额
     */
    private String drawAmt;

    /**
     * 代偿本金总额
     */
    private String principalAmt;

    /**
     * 代偿款项总额
     */
    private String interestAmt;

    /**
     * 代偿本金总额
     */
    private String allFeeAmt;

    /**
     * 代偿日期
     */
    private String claimDate;





}
