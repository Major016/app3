package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Description 队列类型
 * @Date 2020/11/18 10:15
 **/
public enum RuleCategory implements EnumMessage {

    @ApiModelProperty("自催")
    SELF,
    @ApiModelProperty("委外")
    OUTER,
    @ApiModelProperty("机器人")
    ROBOT,
    @ApiModelProperty("法诉")
    LAWSUIT,
    @ApiModelProperty("电催")
    TEL,
    @ApiModelProperty("AI")
    AI,
    @ApiModelProperty("预测外呼")
    FORECAST,
    @ApiModelProperty("调解")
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
