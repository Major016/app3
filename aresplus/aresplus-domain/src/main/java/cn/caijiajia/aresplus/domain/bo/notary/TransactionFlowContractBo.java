package cn.caijiajia.aresplus.domain.bo.notary;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 交易流水bo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionFlowContractBo {


    /**
     * 借据号
     */
    private String billNo;

    /**
     * 证件号
     */
    private String idNo;
    /**
     * 姓名
     */
    private String name;
    /**
     * 银行卡号
     */
    private String bankCardNo;
    /**
     * 交易流水号
     */
    private String serialId;
    /**
     * 交易金额（元）
     */
    private String amount;

    /**
     * 交易时间
     */
    private String tranDate;



}
