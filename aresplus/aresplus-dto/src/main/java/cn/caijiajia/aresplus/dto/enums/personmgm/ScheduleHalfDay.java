package cn.caijiajia.aresplus.dto.enums.personmgm;

import cn.caijiajia.aresplus.dto.enums.EnumMessage;

public enum ScheduleHalfDay implements EnumMessage {
    FIRST_HALF("上半天", 0),

    SECOND_HALF("下半天", 1);

    private final String desc;


    private final Integer code;

    ScheduleHalfDay(String desc, Integer code) {
        this.desc = desc;
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public Integer getCode() {
        return code;
    }
    public static ScheduleHalfDay findByDesc(String desc){
        for (ScheduleHalfDay value : ScheduleHalfDay.values()) {
            if(value.getDesc().equals(desc)){
                return value;
            }
        }
        return null;
    }
}
