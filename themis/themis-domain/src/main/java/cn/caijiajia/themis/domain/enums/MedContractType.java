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
public enum MedContractType {
    /**
     * Debt for debt contract contract type.
     */
    FILING("FILING","立案协议")
    ;
    private final String code;
    private final String desc;

    MedContractType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets by name.
     *
     * @param name the name
     * @return the by name
     */
    public static MedContractType getByName(String name) {
        for (MedContractType value : MedContractType.values()) {
            if (value.name().equals(name)) {
                return value;
            }
        }
        return null;
    }
}
