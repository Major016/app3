package cn.caijiajia.collectionengine.enums;

/**
 * 催收方式
 */
public enum RuleCategory {

    /**
     * 自催
     */
    SELF,

    /**
     * 委外
     */
    OUTER,

    /**
     * 机器人
     */
    ROBOT,

    /**
     * 法诉
     */
    LAWSUIT,

    /**
     * 电催
     */
    TEL,

    /**
     * AI
     */
    AI,

    /**
     * 预测外呼
     */
    FORECAST;

    public static RuleCategory findRuleCategory(String ruleCategory) {
        switch (ruleCategory) {
            case "TEL":
                return RuleCategory.TEL;
            case "SELF":
                return RuleCategory.SELF;
            case "OUTER":
                return RuleCategory.OUTER;
            case "ROBOT":
                return RuleCategory.ROBOT;
            case "LAWSUIT":
                return RuleCategory.LAWSUIT;
            case "AI":
                return RuleCategory.AI;
            case "FORECAST":
                return RuleCategory.FORECAST;
            default:
                return RuleCategory.TEL;
        }

    }
}
