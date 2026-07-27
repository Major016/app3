package cn.caijiajia.collectionchannel.domain.deduct;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 人工单个用户扣款
 *
 * @author shijianpeng
 */
@Data
public class SingleManualDeduct implements Serializable {
    private static final long serialVersionUID = 6250224278495858114L;
    /**
     * 扣款流水号
     */
    private String deductNo;
    /**
     * 客户Uid
     */
    private String uid;
    /**
     * 客户号
     */
    private String caseNumber;
    /**
     * 外部客户号
     */
    private String channelCustNo;
    /**
     * 外部客户UID
     */
    private String channelUid;
    /**
     * 客户姓名
     */
    private String customerName;
    /**
     * 银行卡Id
     */
    private String cardId;
    /**
     * 银行卡号
     */
    private String cardNo;
    /**
     * 所属银行
     */
    private String bankName;
    /**
     * 扣款日期
     */
    private Date deductDate;
    /**
     * 订单扣款金额
     */
    private BigDecimal orderDeductAmount;
    /**
     * 账单扣款金额
     */
    private BigDecimal billDeductAmount;
    /**
     * 是否客户要求：YES-是，NO-否
     */
    private String customerRequirement;
    /**
     * 是否部分扣款
     */
    private Boolean isPartDeduct;
    /**
     * 扣款类型：cn.caijiajia.collectionchannel.dto.constant.deduct.DeductType
     */
    private String deductType;
    /**
     * O系统用户名
     */
    private String oSystemUserName;
    /**
     * 扣款次数限制
     */
    private Integer deductNumberLimit;
    /**
     * 订单
     */
    private List<SingleManualDeductLoan> loans;
    /**
     * 租户
     */
    private String tenantCode;
    /**
     * 操作人
     */
    private Long operatorId;
    /**
     * 操作人用户名
     */
    private String operatorName;

}
