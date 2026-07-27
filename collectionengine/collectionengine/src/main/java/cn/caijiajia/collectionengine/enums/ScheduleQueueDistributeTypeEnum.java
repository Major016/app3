package cn.caijiajia.collectionengine.enums;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/2/27
 */
public enum ScheduleQueueDistributeTypeEnum {
    WORK_DISTRIBUTE(1,"出勤分案"),
    WHOLE_MONTH_DISTRIBUTE(2,"全月分案"),
    WHOLE_MONTH_NOT_DISTRIBUTE(3,"全月不分案"),
    ;
    private Integer code;
    private String desc;

    ScheduleQueueDistributeTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

}
