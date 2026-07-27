package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * 流转类型
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/5
 */
@Getter
public enum LawCaseTurnType {
    /**
     * 类型
     */
    TAG("TAG", "打标"),
    /**
     * 转入
     */
    TURN_IN("TURN_IN", "转入"),
    /**
     * 转出
     */
    TURN_OUT("TURN_OUT", "转出"),
    /**
     * 更改
     */
    CHANGE("CHANGE", "更改");
    private final String code;
    private final String desc;

    LawCaseTurnType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Get by name law case turn type.
     *
     * @param name the name
     * @return the law case turn type
     */
    public static LawCaseTurnType getByName(String name) {
        for (LawCaseTurnType value : LawCaseTurnType.values()) {
            if (value.name().equals(name)) {
                return value;
            }
        }
        return null;
    }
}
