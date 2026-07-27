package cn.caijiajia.collectionchannel.domain.deduct;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * DeductRecordList
 *
 * @author shijianpeng
 */
@Data
public class DeductRecordList implements Serializable {
    private static final long serialVersionUID = -3455867946300708752L;
    /**
     * 流水号
     */
    private String deductNo;
    /**
     * 扣款日期
     */
    private Date deductDate;
    /**
     * 客户号
     */
    private String caseNumber;
    /**
     * 客户姓名
     */
    private String customerName;
    /**
     * 扣款发起金额
     */
    private BigDecimal deductExpectedAmount;
    /**
     * 扣款成功金额
     */
    private BigDecimal deductSuccessAmount;
    /**
     * 扣款方式
     */
    private String deductWay;
    /**
     * 扣款发起人
     */
    private String operatorName;
}
