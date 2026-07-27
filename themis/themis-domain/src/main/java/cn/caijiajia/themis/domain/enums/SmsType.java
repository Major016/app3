package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * The enum Sms type.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /10/9
 */
@Getter
public enum SmsType {
    /**
     * 短信类型
     */
    SELL("SELL","债转短信"),
    /**
     * Buy back sms type.
     */
    BUY_BACK("BUY_BACK","回购短信"),
    ;

    private final String code;
    private final String desc;

    SmsType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets by code.
     *
     * @param code the code
     * @return the by code
     */
    public static SmsType getByCode(String code) {
        for (SmsType value : SmsType.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
