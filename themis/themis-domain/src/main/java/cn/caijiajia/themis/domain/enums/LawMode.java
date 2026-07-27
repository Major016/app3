package cn.caijiajia.themis.domain.enums;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * 法诉、资处业务模式
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/5
 */
@Getter
public enum LawMode {
    /**
     * 业务模式
     */
    DEBT_FOR_DEBT("DEBT_FOR_DEBT", "债转诉讼"),
    /**
     * Proxy law mode.
     */
    PROXY("PROXY", "代理诉讼"),
    /**
     * 资产处置
     */
    ASSET_DISPOSAL("ASSET_DISPOSAL", "资产处置"),

    /**
     * 债转仲裁
     */
    DEBT_FOR_ARB("DEBT_FOR_ARB", "债转仲裁"),
    /**
     * 代理仲裁
     */
    PROXY_ARB("PROXY_ARB", "代理仲裁"),
    ;

    private final String code;
    private final String desc;

    LawMode(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets by code.
     *
     * @param code the code
     * @return the by code
     */
    public static LawMode getByCode(String code) {
        for (LawMode value : LawMode.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

    /**
     * Gets desc by code.
     *
     * @param code the code
     * @return the desc by code
     */
    public static String getDescByCode(String code) {
        LawMode lawMode = getByCode(code);
        if (lawMode == null) {
            return StringUtils.EMPTY;
        }
        return lawMode.getDesc();
    }

}
