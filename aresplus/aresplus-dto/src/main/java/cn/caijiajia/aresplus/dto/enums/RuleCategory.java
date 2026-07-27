package cn.caijiajia.aresplus.dto.enums;

/**
 * 队列类型
 * @author liuyafei
 */
public enum RuleCategory implements EnumMessage {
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
    FORECAST,
    /**
     * 调解
     */
    MEDIATION
    ;

    public static RuleCategory findRuleCategory(String ruleCategory) {
        switch (ruleCategory) {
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
            case "MEDIATION":
                return RuleCategory.MEDIATION;
            default:
                return RuleCategory.TEL;
        }
    }
}
