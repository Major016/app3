package cn.caijiajia.collectionengine.enums;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/3/2
 */
public enum ScheduleConfigTypeEnum {
    /**
     * 固定出勤率
     */
    FIXED_ATTENDANCE,

    /**
     * 固定人数
     */
    FIXED_AMOUNT;

    ScheduleConfigTypeEnum findType(String name){
        switch (name) {
            case "固定出勤率":
                return ScheduleConfigTypeEnum.FIXED_ATTENDANCE;
            case "固定人数":
                return ScheduleConfigTypeEnum.FIXED_AMOUNT;
            default:
                return null;
        }
    }
}
