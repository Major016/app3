package cn.caijiajia.aresjob.enums.personMgm;

/**
 * @Author dengyuanshuai
 * @Description 人员管理自动化规则类型
 * @Date 2023/5/18
 */
public enum PersonManagementRuleConfigTypeEnum {
    /**
     * 人员信息调整
     */
    PERSON("人员信息调整"),
    /**
     * 排班调整
     */
    SCHEDULE("排班调整")
    ;
    private String desc;

    PersonManagementRuleConfigTypeEnum(String desc) {
        this.desc = desc;
    }
    public static String findDescByType(String type){
        for (PersonManagementRuleConfigTypeEnum value : PersonManagementRuleConfigTypeEnum.values()) {
            if(value.name().equals(type)){
                return value.desc;
            }
        }
        return null;
    }

}
