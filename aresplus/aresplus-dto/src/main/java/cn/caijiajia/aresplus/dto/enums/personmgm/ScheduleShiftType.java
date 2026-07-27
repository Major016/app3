package cn.caijiajia.aresplus.dto.enums.personmgm;

import cn.caijiajia.aresplus.dto.enums.EnumMessage;

public enum ScheduleShiftType implements EnumMessage {

    PERSON_INFO_SCHEDULE_ADJUST("PERSON_INFO_SCHEDULE_ADJUST", "单人换班",
            "singleShiftSchedulingListener"),

    REPLACE_SCHEDULE_ADJUST("REPLACE_SCHEDULE_ADJUST","多人换班",
            "mutiShiftSchedulingListener");
    private final String code;

    private final String name;

    private final String value;

    ScheduleShiftType(String code, String name, String value) {
        this.code = code;
        this.name = name;
        this.value = value;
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

    public static String findBean(String code){
        for (ScheduleShiftType type : ScheduleShiftType.values()) {
            if(type.getCode().equals(code)){
                return type.getValue();
            }
        }
        return null;
    }
}
