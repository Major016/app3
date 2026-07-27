package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * The enum Sms status.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/5
 */
@Getter
public enum SmsStatus {
    /**
     * 短信状态
     */
    INIT("INIT","初始化"),
    /**
     * Fail sms status.
     */
    FAIL("FAIL","发送失败"),
    /**
     * Sending sms status.
     */
    SENDING("SENDING","发送中"),
    /**
     * Success sms status.
     */
    SUCCESS("SUCCESS","发送成功")
    ;
    private final String code;
    private final String desc;

    SmsStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets by name.
     *
     * @param name the name
     * @return the by name
     */
    public static SmsStatus getByName(String name) {
        for (SmsStatus value : SmsStatus.values()) {
            if (value.name().equals(name)) {
                return value;
            }
        }
        return null;
    }
}

