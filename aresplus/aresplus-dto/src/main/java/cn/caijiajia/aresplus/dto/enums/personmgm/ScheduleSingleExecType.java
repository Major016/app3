package cn.caijiajia.aresplus.dto.enums.personmgm;

public enum ScheduleSingleExecType {
    SCHEDULE_SINGLE_SHIFT("SCHEDULE_SINGLE_SHIFT", "单人换班", "singleRevertJsonConfigValue"),

    SCHEDULE_MULTIPLE_SHIFT("SCHEDULE_MULTIPLE_SHIFT","多人换班", "mutiRevertJsonConfigValue"),

    SCHEDULE_OVERTIME_APPLICATION("SCHEDULE_OVERTIME_APPLICATION", "加班申请", "overTimeRevertJsonConfigValue"),

    SCHEDULE_LEAVE_APPLICATION("SCHEDULE_LEAVE_APPLICATION","请假申请", "leaveRevertJsonConfigValue"),

    SCHEDULE_OVERTIME_CANCEL("SCHEDULE_OVERTIME_CANCEL", "加班取消", "cancelRevertJsonConfigValue"),

    SCHEDULE_LEAVE_CANCEL("SCHEDULE_LEAVE_CANCEL", "请假取消", "cancelRevertJsonConfigValue");

    private final String code;

    private final String name;

    private final String beanName;

    ScheduleSingleExecType(String code, String name, String beanName) {
        this.code = code;
        this.name = name;
        this.beanName = beanName;
    }

    public String getName() {
        return name;
    }


    public String getCode() {
        return code;
    }

    public String getBeanName() {
        return beanName;
    }


    public static String getBeanName(String code){
        for (ScheduleSingleExecType type : ScheduleSingleExecType.values()) {
            if(type.getCode().equals(code)){
                return type.getBeanName();
            }
        }
        return null;
    }

}
