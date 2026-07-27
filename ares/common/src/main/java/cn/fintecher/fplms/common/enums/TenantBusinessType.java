package cn.fintecher.fplms.common.enums;

import lombok.Getter;

/**
 * 租户业务类型
 *
 * @author shijianpeng
 */
@Getter
public enum TenantBusinessType implements EnumMessage {
    /**
     * 调解
     */
    MEDIATION("MEDIATION", "调解"),
    /**
     * 催收
     */
    COLLECTION("COLLECTION", "催收");

    /**
     * code
     */
    private final String code;
    /**
     * 描述
     */
    private final String desc;

    TenantBusinessType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
