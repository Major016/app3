package cn.caijiajia.aresplus.dto.enums.personmgm;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/8
 */
public enum PersonRoleAdjustEnum {
    ADD("追加"),
    COVER("覆盖"),
    DELETE("移除")
    ;
    private String desc;

    PersonRoleAdjustEnum(String desc) {
        this.desc = desc;
    }
    public static PersonRoleAdjustEnum findPersonRoleAdjustEnum(String name){
        for (PersonRoleAdjustEnum value : PersonRoleAdjustEnum.values()) {
            if(value.name().equals(name)){
                return value;
            }
        }
        return null;
    }
}
