package cn.caijiajia.collection.common.constant;

/**
 * Created by xuhualong on 2017/1/4.
 */
public enum AvayaFileParserEnum {
    REUSLTFILE("REUSLTFILE", "1", "结果文件", "resultFileParser"),

    AGENT_ORIGINAL("ORIGINAL", "1", "坐席原始数据", "originalAgentParser"),

    AUTO_ORIGINAL("ORIGINAL", "2", "预测外呼原始数据", "originalAutoDiallParser"),
    MANUAL_ORIGINAL("ORIGINAL", "3", "手动外呼原始数据", "originalManualDialParser"),


    TASK_ORIGINAL("ORIGINAL", "4", "任务原始数据", "originalTaskParser"),

    TASK_SUM("REPORT", "1", "任务汇总统计", "reportTaskParser"),
    AGENT_DATA_SUM("REPORT", "2", "坐席数据统计", "reportAgentParser"),
    CALL_RESULT("REPORT", "3", "呼叫结果汇总统计", "reportCallResultParser"),
    AGENT_LOGIN_IN_OUT("REPORT", "4", "坐席签入签出", "reportLoginParser"),
    AGENT_DAY_REPORT("REPORT", "5", "坐席工作情况日报", "reportAgentDailyParser"),
    AGENT_WORK_HOUR_REPORT("REPORT", "6", "坐席工作量时报", "reportAgentByHourParser"),
    CALL_DETAIL("REPORT", "7", "通话详单", "reportCallDetailParser"),;

    AvayaFileParserEnum(String type, String subtype, String desc, String implName) {
        this.type = type;
        this.subtype = subtype;
        this.desc = desc;
        this.implName = implName;
    }

    private String type;
    private String subtype;
    private String desc;
    private String implName;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getImplName() {
        return implName;
    }

    public void setImplName(String implName) {
        this.implName = implName;
    }

    public String getSubtype() {
        return subtype;
    }

    public void setSubtype(String subtype) {
        this.subtype = subtype;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public static AvayaFileParserEnum getParser(String type, String subtype) {

        for (AvayaFileParserEnum parserEnum : AvayaFileParserEnum.values()) {

            if (parserEnum.getType().equals(type) && subtype.equals(parserEnum.getSubtype())) {
                return parserEnum;
            }
        }

        return null;


    }
}
