package cn.caijiajia.aresplus.dto.enums.personmgm;

/**
 * @Author dengyuanshuai
 * @Description 人员管理自动化执行项分组类型
 * @Date 2023/5/19
 */
public enum PersonManagementItemGroupEnum {
    /**
     * 人员基本信息
     */
    PERSON("PERSON", "人员基本信息"),
    /**
     * 人员其他信息
     */
    OTHER("OTHER", "人员其他信息"),
    /**
     * 递补规则
     */
    REPLACE("REPLACE", "递补规则"),
    /**
     * 排班调整
     */
    SCHEDULE("SCHEDULE", "排班调整");

    private final String code;

    private final String name;

    PersonManagementItemGroupEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }


    public static String findName(String code){
        for (PersonManagementItemGroupEnum type : PersonManagementItemGroupEnum.values()) {
            if(type.getCode().equals(code)){
                return type.getName();
            }
        }
        return code;
    }
}
