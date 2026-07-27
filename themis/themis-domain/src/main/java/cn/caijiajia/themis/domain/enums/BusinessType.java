package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * BusinessType
 *
 * @author shijianpeng
 */
@Getter
public enum BusinessType {
    /**
     * 法诉
     */
    LAW("LAW", "法诉"),
    /**
     * 资处
     */
    ASSET("ASSET", "资处"),
    ;

    private final String code;
    private final String desc;

    BusinessType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
