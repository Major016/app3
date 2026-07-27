package cn.caijiajia.collectioncore.domain.enums;

public enum PredictCallConditionEnum {
    /**
     * 等于
     */
    EQUALS,
    /**
     * 不等于
     */
    NOT_EQUALS,
    /**
     * 介于（包含等于）
     */
    BETWEEN,
    /**
     * 小于
     */
    LESS,
    /**
     * 小于等于
     */
    LESS_OR_EQUALS,
    /**
     * 大于
     */
    GREATER,
    /**
     * 大于等于
     */
    GREATER_OR_EQUALS,
    /**
     * 在n个值中一个
     */
    IN,
    /**
     * 首位匹配
     */
    FIRST_CHAR_MATCH,
    /**
     * 并且
     */
    AND,
    /**
     * 或者
     */
    OR,
    /**
     * 头两位匹配
     */
    TOP_TWO_CHAR_MATCH,
    /**
     * 最后一位匹配
     */
    LAST_CHAR_MATCH,
    /**
     * 最后两位匹配
     */
    AFTER_TWO_CHAR_MATCH,
    /**
     * 不介于
     */
    NOT_BETWEEN,
    /**
     * 不在n个值中一个
     */
    NOT_IN,
    /**
     * 非首位匹配
     */
    NOT_FIRST_CHAR_MATCH,
    /**
     * 非头两位匹配
     */
    NOT_TOP_TWO_CHAR_MATCH,
    /**
     * 非最后一位
     */
    NOT_LAST_CHAR_MATCH,
    /**
     * 非最后两位
     */
    NOT_AFTER_TWO_CHAR_MATCH,

    //首第1位匹配
    TOP_NUMBER_1_MATCH,

    //末第1位匹配
    AFTER_NUMBER_1_MATCH,

    //首第2位匹配
    TOP_NUMBER_2_MATCH,

    //末第2位匹配
    AFTER_NUMBER_2_MATCH,

    //首第3位匹配
    TOP_NUMBER_3_MATCH,

    //末第3位匹配
    AFTER_NUMBER_3_MATCH,

    //首第4位匹配
    TOP_NUMBER_4_MATCH,

    //末第4位匹配
    AFTER_NUMBER_4_MATCH,

    //首第5位匹配
    TOP_NUMBER_5_MATCH,

    //末第5位匹配
    AFTER_NUMBER_5_MATCH,

    //首第6位匹配
    TOP_NUMBER_6_MATCH,

    //末第6位匹配
    AFTER_NUMBER_6_MATCH,

    //首第7位匹配
    TOP_NUMBER_7_MATCH,

    //末第7位匹配
    AFTER_NUMBER_7_MATCH,

    //首第8位匹配
    TOP_NUMBER_8_MATCH,

    //末第8位匹配
    AFTER_NUMBER_8_MATCH,

    //首第9位匹配
    TOP_NUMBER_9_MATCH,

    //末第9位匹配
    AFTER_NUMBER_9_MATCH,

    //首第10位匹配
    TOP_NUMBER_10_MATCH,

    //末第10位匹配
    AFTER_NUMBER_10_MATCH,

    //首第11位匹配
    TOP_NUMBER_11_MATCH,

    //末第11位匹配
    AFTER_NUMBER_11_MATCH,

    //首第12位匹配
    TOP_NUMBER_12_MATCH,

    //末第12位匹配
    AFTER_NUMBER_12_MATCH,

    //首第13位匹配
    TOP_NUMBER_13_MATCH,

    //末第13位匹配
    AFTER_NUMBER_13_MATCH,

    //首第14位匹配
    TOP_NUMBER_14_MATCH,

    //末第14位匹配
    AFTER_NUMBER_14_MATCH,

    //首第15位匹配
    TOP_NUMBER_15_MATCH,

    //末第15位匹配
    AFTER_NUMBER_15_MATCH,

    //首第16位匹配
    TOP_NUMBER_16_MATCH,

    //末第16位匹配
    AFTER_NUMBER_16_MATCH,

    //首N位匹配
    TOP_N_CHAR_MATCH,

    //末N位匹配
    AFTER_N_CHAR_MATCH;

}
