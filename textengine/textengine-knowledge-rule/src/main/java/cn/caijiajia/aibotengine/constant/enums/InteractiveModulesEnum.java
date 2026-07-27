package cn.caijiajia.aibotengine.constant.enums;


/**
 * 交互模块 ENUM
 *
 * @author liuxiang
 * @date 2021/11/17 16:06
 */
public enum InteractiveModulesEnum {

    CONTENT_FILTERING( "内容筛选模块"),
    CONFIRMATION_OF_INFORMATION( "信息确认模块"),
    COLLECT_WORD_SLOTS( "收集词槽模块"),
    REPLY_ACTION( "回复动作模块");

    private final String interactiveModulesDesc;

    InteractiveModulesEnum(String interactiveModulesDesc) {
        this.interactiveModulesDesc = interactiveModulesDesc;
    }

    public String getDesc() {
        return interactiveModulesDesc;
    }
}
