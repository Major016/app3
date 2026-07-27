package cn.caijiajia.aresjob.enums.personMgm;


import cn.caijiajia.aresjob.enums.EnumMessage;

public enum ScheduleHalfDay implements EnumMessage {
    FIRST_HALF("上半天"),

    SECOND_HALF("下半天");

    private final String desc;

    ScheduleHalfDay(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
