package cn.caijiajia.aresplus.dto.enums.personmgm;

import cn.caijiajia.aresplus.dto.enums.EnumMessage;

public enum ScheduleExecType implements EnumMessage {

    SCHEDULE_SINGLE_SHIFT("SCHEDULE_SINGLE_SHIFT", "单人换班", "singleShiftSchedulingListener", "singleShiftScheduling"),

    SCHEDULE_MULTIPLE_SHIFT("SCHEDULE_MULTIPLE_SHIFT","多人换班", "mutiShiftSchedulingListener", "mutiShiftScheduling"),

    SCHEDULE_OVERTIME_APPLICATION("SCHEDULE_OVERTIME_APPLICATION", "加班申请", "overtimeSchedulingListener", "overTimeApplyScheduling"),

    SCHEDULE_LEAVE_APPLICATION("SCHEDULE_LEAVE_APPLICATION","请假申请", "leaveSchedulingListener", "leaveApplyScheduling"),

    SCHEDULE_OVERTIME_CANCEL("SCHEDULE_OVERTIME_CANCEL", "加班取消", "cancelSchedulingListener", "overTimeCancelScheduling"),

    SCHEDULE_LEAVE_CANCEL("SCHEDULE_LEAVE_CANCEL", "请假取消", "cancelSchedulingListener", "leaveCancelScheduling"),

    SCHEDULE_SINGLE_SHIFT_BATCH("SCHEDULE_SINGLE_SHIFT_BATCH", "单人换班", "singleShiftSchedulingListener", "singleShiftScheduling"),

    SCHEDULE_MULTIPLE_SHIFT_BATCH("SCHEDULE_MULTIPLE_SHIFT_BATCH","多人换班", "mutiShiftSchedulingListener", "mutiShiftScheduling"),

    SCHEDULE_OVERTIME_APPLICATION_BATCH("SCHEDULE_OVERTIME_APPLICATION_BATCH", "加班申请", "overtimeSchedulingListener", "overTimeApplyScheduling"),

    SCHEDULE_LEAVE_APPLICATION_BATCH("SCHEDULE_LEAVE_APPLICATION_BATCH","请假申请", "leaveSchedulingListener", "leaveApplyScheduling"),

    SCHEDULE_OVERTIME_CANCEL_BATCH("SCHEDULE_OVERTIME_CANCEL_BATCH", "加班取消", "cancelSchedulingListener", "overTimeCancelScheduling"),

    SCHEDULE_LEAVE_CANCEL_BATCH("SCHEDULE_LEAVE_CANCEL_BATCH", "请假取消", "cancelSchedulingListener", "leaveCancelScheduling");

    private final String code;

    private final String name;

    private final String value;

    private final String check;

    ScheduleExecType(String code, String name, String value, String check) {
        this.code = code;
        this.name = name;
        this.value = value;
        this.check = check;
    }

    public String getName() {
        return name;
    }

    public String getValue() {
        return value;
    }

    public String getCode() {
        return code;
    }

    public String getCheck() {
        return check;
    }

    public static String findBean(String code){
        for (ScheduleExecType type : ScheduleExecType.values()) {
            if(type.getCode().equals(code)){
                return type.getValue();
            }
        }
        return null;
    }

    public static String findCheck(String code){
        for (ScheduleExecType type : ScheduleExecType.values()) {
            if(type.getCode().equals(code)){
                return type.getCheck();
            }
        }
        return null;
    }

    public static boolean checkIfIllegalCode(String code){
        for (ScheduleExecType type : ScheduleExecType.values()) {
            if(type.getCode().equals(code)){
                return true;
            }
        }
        return false;
    }
}
