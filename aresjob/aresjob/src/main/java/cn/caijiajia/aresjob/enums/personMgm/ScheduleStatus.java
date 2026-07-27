package cn.caijiajia.aresjob.enums.personMgm;

import cn.caijiajia.aresjob.enums.EnumMessage;
import io.swagger.annotations.ApiModelProperty;

public enum ScheduleStatus implements EnumMessage {
    @ApiModelProperty("班")
    SCHEDULE("班"),

    @ApiModelProperty("休")
    REST("休"),

    @ApiModelProperty("年假")
    YEAR_REST("年假"),

    @ApiModelProperty("事假")
    CASE_REST("事假"),

    @ApiModelProperty("病假")
    ILLNESS_REST("病假");

    private final String name;


    ScheduleStatus(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public static Boolean checkIfInName(String name){
        for (ScheduleStatus value : ScheduleStatus.values()) {
            if(value.getName().equals(name)){
                return true;
            }
        }
        return false;
    }


}
