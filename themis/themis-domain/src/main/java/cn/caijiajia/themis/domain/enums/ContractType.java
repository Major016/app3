package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * The enum Contract type.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/5
 */
@Getter
public enum ContractType {
    /**
     * Debt for debt contract contract type.
     */
    DEBT_FOR_DEBT_CONTRACT("DEBT_FOR_DEBT_CONTRACT","债转协议"),
    /**
     * Buy back contract contract type.
     */
    BUY_BACK_CONTRACT("BUY_BACK_CONTRACT","回购协议"),
    /**
     * Debt to sms receipt contract contract type.
     */
    DEBT_TO_SMS_RECEIPT_CONTRACT("DEBT_TO_SMS_RECEIPT_CONTRACT","债转短信回执")
    ;
    private final String code;
    private final String desc;

    ContractType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets by name.
     *
     * @param name the name
     * @return the by name
     */
    public static ContractType getByName(String name) {
        for (ContractType value : ContractType.values()) {
            if (value.name().equals(name)) {
                return value;
            }
        }
        return null;
    }
}
