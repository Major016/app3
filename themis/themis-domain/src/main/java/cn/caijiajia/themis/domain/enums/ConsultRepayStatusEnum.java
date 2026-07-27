package cn.caijiajia.themis.domain.enums;

import org.apache.commons.lang3.StringUtils;

/**
 * 协商还款状态
 *
 * @author andone1024
 */
public enum ConsultRepayStatusEnum {

    /**
     * Under approval consult repay status enum.
     */
    UNDER_APPROVAL("UNDER_APPROVAL", "审批中"),
    /**
     * Approval rejection consult repay status enum.
     */
    APPROVAL_REJECTION("APPROVAL_REJECTION", "审批拒绝"),
    /**
     * Repayment in progress consult repay status enum.
     */
    REPAYMENT_IN_PROGRESS("REPAYMENT_IN_PROGRESS", "还款中"),
    /**
     * Repaid consult repay status enum.
     */
    REPAID("REPAID", "已还款"),
    /**
     * Settled consult repay status enum.
     */
    SETTLED("SETTLED", "已结清")
    ;

    /**
     * The Code.
     */
    final String code;
    /**
     * The Desc.
     */
    final String desc;

    ConsultRepayStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets code.
     *
     * @return the code
     */
    public String getCode() {
        return code;
    }

    /**
     * Gets desc.
     *
     * @return the desc
     */
    public String getDesc() {
        return desc;
    }

    /**
     * Gets desc by code.
     *
     * @param code the code
     * @return the desc by code
     */
    public static String getDescByCode(String code) {
        ConsultRepayStatusEnum item = getByCode(code);
        if (item == null) {
            return StringUtils.EMPTY;
        }
        return item.getDesc();
    }

    /**
     * Gets by code.
     *
     * @param code the code
     * @return the by code
     */
    public static ConsultRepayStatusEnum getByCode(String code) {
        for (ConsultRepayStatusEnum item : ConsultRepayStatusEnum.values()) {
            if (item.getCode().equals(code)) {
                return item;
            }
        }
        return null;
    }
}
