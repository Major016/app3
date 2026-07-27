package cn.caijiajia.collectionmeasure.domain.enums;

import lombok.Getter;

/**
 * 计算类型
 */
@Getter
public enum CalculateType {
    /**
     * 是
     */
    ADD("ADD", "+","新增"),
    /**
     * 否
     */
    SUBTRACT("SUBTRACT", "-","减法"),
    ;

    private final String code;
    private final String symbol;
    private final String desc;

    CalculateType(String code, String symbol, String desc) {
        this.code = code;
        this.symbol = symbol;
        this.desc = desc;
    }

    /***
     * 根据类型获取计算符号
     *
     * @param code code
     * @return String
     */
    public static String getSymbolByCode(String code) {
        for (CalculateType calculateType : CalculateType.values()) {
            if (calculateType.getCode().equals(code)) {
                return calculateType.getSymbol();
            }
        }
        return "";
    }

}
