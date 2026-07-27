package cn.caijiajia.aresplus.dto.enums.personmgm;

/**
 * @Author dengyuanshuai
 * @Description 人员管理自动化审批流
 * @Date 2023/5/19
 */
public enum PersonManagementBpmCodeEnum {
    /**
     * 贷后人员信息变更流程
     */
    PERSON_BPM("PERSON_BPM", "贷后人员信息变更", "collection_personinfo_adj"),
    /**
     * 贷后班表状态调整流程
     */
    SCHEDULE_BPM("SCHEDULE_BPM", "贷后班表状态调整", "collection_schedule_adj"),
    /**
     * 空流程
     */
    BLANK_BPM("BLANK_BPM", "空流程", "");

    private final String code;

    private final String name;


    private final String processKey;

    PersonManagementBpmCodeEnum(String code, String name, String processKey) {
        this.code = code;
        this.name = name;
        this.processKey = processKey;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public String getProcessKey() {return processKey;}


    public static String findNameByCode(String code){
        for (PersonManagementBpmCodeEnum type : PersonManagementBpmCodeEnum.values()) {
            if(type.getCode().equals(code)){
                return type.getName();
            }
        }
        return code;
    }

    public static PersonManagementBpmCodeEnum findByCode(String code){
        for (PersonManagementBpmCodeEnum type : PersonManagementBpmCodeEnum.values()) {
            if(type.getCode().equals(code)){
                return type;
            }
        }
        return null;
    }

}
