package cn.caijiajia.collectionmeasure.domain.enums;


import lombok.Getter;

/**
 * 运算符枚举
 */
@Getter
public enum BadgeOperatorEnum {

    EQUALS("==", "等于"),
    NOT_EQUALS("!=", "不等于"),
    GREATER_THAN(">", "大于"),
    GREATER_THAN_OR_EQUAL(">=", "大于等于"),
    LESS_THAN("<", "小于"),
    LESS_THAN_OR_EQUAL("<=", "小于等于"),
    STRING_EMPTY("STRING_EMPTY", "字符串值为空"),
    STRING_NOT_EMPTY("STRING_NOT_EMPTY", "字符串值不为空"),
    STRING_EQUALS("STRING_EQUALS", "字符串值等于");

    private final String code;
    private final String desc;

    BadgeOperatorEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据code获取枚举
     *
     * @param code code
     * @return BadgeOperatorEnum
     */
    public static BadgeOperatorEnum fromCode(String code) {
        for (BadgeOperatorEnum op : values()) {
            if (op.code.equals(code)) {
                return op;
            }
        }
        return null;
    }
}
