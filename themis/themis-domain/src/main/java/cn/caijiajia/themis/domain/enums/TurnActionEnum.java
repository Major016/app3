package cn.caijiajia.themis.domain.enums.mediate;

import lombok.Getter;

/**
 * @author Vinson
 * @version 1.0
 * @description: 案件流转动作枚举
 * @date 2024/8/7 21:57
 */
@Getter
public enum TurnActionEnum {

    /**
     * ALLOCATE-分案
     */
    ALLOCATE("ALLOCATE", "分案"),
    /**
     * MEDIATION_CLOSE-结案
     */
    MEDIATION_CLOSE("MEDIATION_CLOSE", "结案"),
    /**
     * OVERDUE-过期
     */
    OVERDUE("OVERDUE", "过期");

    private final String code;
    private final String desc;

    TurnActionEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static TurnActionEnum getByCode(String code) {
        for (TurnActionEnum value : TurnActionEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
