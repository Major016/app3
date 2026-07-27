package cn.caijiajia.aresjob.enums.personMgm;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/8
 */
public enum PersonCaseAdjustEnum {
    NEXT_DAY_AVERAGE("案件次日均撒"),
    NEXT_DAY_AVERAGE_TEL("案件次日均撒（电催）"),
    NEXT_DAY_AVERAGE_OUTER("案件次日均撒（委外）")
    ;
    private String desc;

    PersonCaseAdjustEnum(String desc) {
        this.desc = desc;
    }

    public static  PersonCaseAdjustEnum findPersonCaseAdjustEnum(String name){
        for (PersonCaseAdjustEnum value : PersonCaseAdjustEnum.values()) {
            if(value.name().equals(name)){
                return value;
            }
        }
        return null;
    }

}
