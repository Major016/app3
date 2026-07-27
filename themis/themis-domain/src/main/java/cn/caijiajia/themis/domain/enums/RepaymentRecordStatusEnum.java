package cn.caijiajia.themis.domain.enums;

import org.apache.commons.lang3.StringUtils;

/**
 * 还款流水状态
 *
 * @author andone1024
 */
public enum RepaymentRecordStatusEnum {

    /**
     * To be verified repayment record status enum.
     */
    TO_BE_VERIFIED("TO_BE_VERIFIED", "待核对"),
    /**
     * Verified fail repayment record status enum.
     */
    VERIFIED_FAIL("VERIFIED_FAIL", "核对不通过"),
    /**
     * Verified success repayment record status enum.
     */
    VERIFIED_SUCCESS("VERIFIED_SUCCESS", "核对通过")
    ;

    /**
     * The Code.
     */
    final String code;
    /**
     * The Desc.
     */
    final String desc;

    RepaymentRecordStatusEnum(String code, String desc) {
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
        RepaymentRecordStatusEnum item = getByCode(code);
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
    public static RepaymentRecordStatusEnum getByCode(String code) {
        for (RepaymentRecordStatusEnum item : RepaymentRecordStatusEnum.values()) {
            if (item.getCode().equals(code)) {
                return item;
            }
        }
        return null;
    }
}
