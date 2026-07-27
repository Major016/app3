package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * The enum Contract status.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/5
 */
@Getter
public enum ContractStatus {
    /**
     * Init contract status.
     */
    INIT("INIT","初始化"),
    /**
     * Fail contract status.
     */
    FAIL("FAIL","生成失败"),
    /**
     * Generated contract status.
     */
    GENERATED("GENERATED","已生成"),
    /**
     * To be sign contract status.
     */
    TO_BE_SIGN("TO_BE_SIGN","待签章"),
    /**
     * Sign contract status.
     */
    SIGN("SIGN","已签章")
    ;
    private final String code;
    private final String desc;

    ContractStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets by name.
     *
     * @param name the name
     * @return the by name
     */
    public static ContractStatus getByName(String name) {
        for (ContractStatus value : ContractStatus.values()) {
            if (value.name().equals(name)) {
                return value;
            }
        }
        return null;
    }
}
