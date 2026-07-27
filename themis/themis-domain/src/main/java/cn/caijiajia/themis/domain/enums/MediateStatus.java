package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * 调解结果
 *
 * @author qiumingli
 */
@Getter
public enum MediateStatus {
    /**
     * 调解结果
     */
    SUCCESS("SUCCESS", "调解成功"),
    FAIL("FAIL", "调解失败"),
    ;

    private final String code;
    private final String desc;

    MediateStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static MediateStatus getByCode(String code) {
        for (MediateStatus value : MediateStatus.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

}
