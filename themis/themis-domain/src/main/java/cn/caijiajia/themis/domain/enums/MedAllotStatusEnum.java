package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * 调解案件分配状态枚举
 */
@Getter
public enum MedAllotStatusEnum {
    /**
     * 已分配
     */
    ALLOT("ALLOT", "已分配"),
    /**
     * 待分配
     */
    UNALLOT("UNALLOT", "待分配")
    ;

    private final String code;
    private final String desc;

    MedAllotStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets by code.
     *
     * @param code the code
     * @return the by code
     */
    public static MedAllotStatusEnum getByCode(String code) {
        for (MedAllotStatusEnum value : MedAllotStatusEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }


}
