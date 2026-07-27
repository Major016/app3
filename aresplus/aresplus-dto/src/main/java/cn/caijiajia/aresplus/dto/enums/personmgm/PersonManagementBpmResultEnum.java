package cn.caijiajia.aresplus.dto.enums.personmgm;

/**
 * @Author dengyuanshuai
 * @Description 人员管理自动化bpm审批结果
 * @Date 2023/5/18
 */
public enum PersonManagementBpmResultEnum {
    /**
     * 拒绝
     */
    REFUSED("REFUSED", "拒绝", "STATUS_REJECTED"),
    /**
     * 通过
     */
    PASS("PASS", "通过", "STATUS_APPROVED");

    private final String code;

    private final String name;

    private final String bpmResult;

    PersonManagementBpmResultEnum(String code, String name, String bpmResult) {
        this.code = code;
        this.name = name;
        this.bpmResult = bpmResult;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public String getBpmResult() {return bpmResult;}

    public static String findName(String code){
        for (PersonManagementBpmResultEnum type : PersonManagementBpmResultEnum.values()) {
            if(type.getCode().equals(code)){
                return type.getName();
            }
        }
        return code;
    }
    public static PersonManagementBpmResultEnum findByBpmResult(String bpmResult){
        for (PersonManagementBpmResultEnum type : PersonManagementBpmResultEnum.values()) {
            if(type.getBpmResult().equals(bpmResult)){
                return type;
            }
        }
        return null;
    }

}
