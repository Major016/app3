package cn.caijiajia.collection.common.constant;

/**
 * Created by xuhualong on 2016/12/28.
 */
public enum AvayaOriginalTypeEnum {

    SEAT_ORIGINAL("1", "坐席原始数据"),

    PCS_ORIGINAL("2", "预测外呼原始数据"),

    MANUAL_CALL_ORIGINAL("3", "手动外呼原始数据"),

    TASK_ORIGINAL("4", "任务原始数据"),;

     AvayaOriginalTypeEnum(String type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    private String type;
    private String desc;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }


}
