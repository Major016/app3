package cn.caijiajia.aresplus.dto.enums.personmgm;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/8
 */
public enum PersonScheduleOperationTypeEnum {
    SCHEDULE("上传班表"),
    DIMISSION("离职调整");

    private String desc;

    public String getDesc() {
        return desc;
    }

    PersonScheduleOperationTypeEnum(String desc) {
        this.desc = desc;
    }

    public static  PersonScheduleOperationTypeEnum findOperationTypeEnum(String name){
        for (PersonScheduleOperationTypeEnum value : PersonScheduleOperationTypeEnum.values()) {
            if(value.name().equals(name)){
                return value;
            }
        }
        return null;
    }
}
