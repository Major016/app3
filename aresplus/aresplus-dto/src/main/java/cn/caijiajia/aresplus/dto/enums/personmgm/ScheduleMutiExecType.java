package cn.caijiajia.aresplus.dto.enums.personmgm;

public enum ScheduleMutiExecType {
    SCHEDULE_SINGLE_SHIFT_BATCH("SCHEDULE_SINGLE_SHIFT_BATCH", "单人换班"),

    SCHEDULE_MULTIPLE_SHIFT_BATCH("SCHEDULE_MULTIPLE_SHIFT_BATCH","多人换班"),

    SCHEDULE_OVERTIME_APPLICATION_BATCH("SCHEDULE_OVERTIME_APPLICATION_BATCH", "加班申请"),

    SCHEDULE_LEAVE_APPLICATION_BATCH("SCHEDULE_LEAVE_APPLICATION_BATCH","请假申请"),

    SCHEDULE_OVERTIME_CANCEL_BATCH("SCHEDULE_OVERTIME_CANCEL_BATCH", "加班取消"),

    SCHEDULE_LEAVE_CANCEL_BATCH("SCHEDULE_LEAVE_CANCEL_BATCH", "请假取消");

    private final String code;

    private final String name;

    ScheduleMutiExecType(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getName() {
        return name;
    }


    public String getCode() {
        return code;
    }

    public static boolean checkIfIllegalCode(String code){
        for (ScheduleMutiExecType type : ScheduleMutiExecType.values()) {
            if(type.getCode().equals(code)){
                return true;
            }
        }
        return false;
    }


}
