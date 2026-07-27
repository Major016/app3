package cn.caijiajia.aresplus.dto.enums.personmgm;

/**
 * @Author dengyuanshuai
 * @Description 人员管理自动化配置模式
 * @Date 2023/5/19
 */
public enum PersonManagementRuleConfigModeEnum {
    /**
     * 预定义模式
     */
    PRE_CONFIG("predefined"),
    /**
     * 自定义模式
     */
    CUSTOM_CONFIG("customize")
    ;

    public String getName() {
        return name;
    }

    private String name;
    PersonManagementRuleConfigModeEnum(String name) {
        this.name = name;
    }



}
