package cn.caijiajia.aresplus.dto.enums.personmgm;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/8
 */
public enum PersonRuleCodeAdjustEnum {
    REMOVE("默认移除"),
    CUSTOMIZE_ADD("自定义添加"),
    PRE_ADD("预添加")
    ;
    private String desc;

    public String getDesc() {
        return desc;
    }

    PersonRuleCodeAdjustEnum(String desc) {
        this.desc = desc;
    }
    public static PersonRuleCodeAdjustEnum findPersonRuleCodeAdjustEnum(String name){
        for (PersonRuleCodeAdjustEnum value : PersonRuleCodeAdjustEnum.values()) {
            if(value.name().equals(name)){
                return value;
            }
        }
        return null;
    }
}
