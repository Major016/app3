package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * 法诉案件分配状态枚举
 *
 * @author Claude
 * @date 2026-02-03
 */
@Getter
public enum LawAllotStatusEnum {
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

    LawAllotStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据 code 获取枚举
     *
     * @param code 状态码
     * @return 枚举对象，如果未找到返回 null
     */
    public static LawAllotStatusEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (LawAllotStatusEnum value : LawAllotStatusEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

}
