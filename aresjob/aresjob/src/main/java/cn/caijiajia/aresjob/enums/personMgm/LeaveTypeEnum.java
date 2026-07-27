package cn.caijiajia.aresjob.enums.personMgm;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/7
 */
public enum LeaveTypeEnum {
    //请假类型：sick_leave：病假annual_leave：年假 compassionate_leave：事假

    //不是上述三个就是scheduling_other：其他

    sick_leave("病假"),
    annual_leave("年假"),
    compassionate_leave("事假"),
    scheduling_other("其他")
    ;

    private  String desc;

    public String getDesc() {
        return desc;
    }

    LeaveTypeEnum(String desc) {
        this.desc = desc;
    }
    public static LeaveTypeEnum findEnumByCode(String key){
        for (LeaveTypeEnum value : LeaveTypeEnum.values()) {
            if(value.name().equals(key)){
               return value;
            }
        }
        return null;
    }
    public static LeaveTypeEnum findEnumByDesc(String desc){
        for (LeaveTypeEnum value : LeaveTypeEnum.values()) {
            if(value.getDesc().equals(desc)){
                return value;
            }
        }
        return scheduling_other;
    }

}
