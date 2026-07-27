package cn.caijiajia.collection.common.constant;

/**
 * Created by xuhualong on 2016/12/28.
 */
public enum AvayaReportTypeEnum {


    TASK_SUM("1", "任务汇总统计"),
    AGENT_DATA_SUM("2", "坐席数据统计"),
    CALL_RESULT("3", "坐席数据统计"),
    AGENT_LOGIN_IN_OUT("4", "坐席签入签出"),
    AGENT_DAY_REPORT("5", "坐席工作情况日报"),
    AGENT_WORK_HOUR_REPORT("6", "坐席工作量时报"),
    CALL_DETAIL("7", "通话详单"),;


    AvayaReportTypeEnum(String type, String desc) {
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
