package cn.caijiajia.aresjob.enums.personMgm;

import cn.caijiajia.aresjob.enums.EnumMessage;
import io.swagger.annotations.ApiModelProperty;

public enum CallAssistType implements EnumMessage {
    @ApiModelProperty("实时辅助")
    SYNC_ASSIST,
    @ApiModelProperty("离线辅助")
    OFFINE_ASSIST,
    @ApiModelProperty("不参与")
    NO_ASSIST;

    public static boolean checkIfInEnum(String code){
        for (CallAssistType type : CallAssistType.values()) {
            if(type.name().equals(code)){
                return true;
            }
        }
        return false;
    }

}
