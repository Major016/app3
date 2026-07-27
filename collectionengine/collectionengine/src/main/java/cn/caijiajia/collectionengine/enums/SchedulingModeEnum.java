package cn.caijiajia.collectionengine.enums;

/**
 * SchedulingModeEnum
 */
public enum SchedulingModeEnum {
    WHOLE_MONTH(1,"全月模式"),
    HALF_MONTH(2,"半月模式"),
    ;
    private Integer code;
    private String desc;

    SchedulingModeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    /**
     * 根据code获取描述
     * @param code code
     * @return String
     */
    public static String getDescByCode(Integer code){
        for(SchedulingModeEnum schedulingModeEnum : SchedulingModeEnum.values()){
            if(schedulingModeEnum.code.equals(code)){
                return schedulingModeEnum.desc;
            }
        }
        return null;
    }

}
