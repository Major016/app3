package cn.caijiajia.aresplus.dto.enums.personmgm;

/**
 * @Author dengyuanshuai
 * @Description 人员管理自动化任务状态
 * @Date 2023/5/18
 */
public enum PersonManagementTaskStatusEnum {
    /**
     * 待执行
     */
    INIT("INIT", "待执行"),
    /**
     * 执行中
     */
    RUNNING("RUNNING", "执行中"),
    /**
     * 部分执行
     */
    PART_DONE("PART_DONE", "部分执行"),
    /**
     * 失败
     */
    FAIL("FAIL", "失败"),
    /**
     * 成功
     */
    SUCCESS("SUCCESS", "成功");

    private final String code;

    private final String name;

    PersonManagementTaskStatusEnum(String code, String name) {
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
        for (PersonManagementTaskStatusEnum type : PersonManagementTaskStatusEnum.values()) {
            if(type.getCode().equals(code)){
                return type.getName();
            }
        }
        return null;
    }
}
