package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 坐席辅助类型
 */
public enum CallAssistType implements EnumMessage {
    @ApiModelProperty("实时辅助")
    SYNC_ASSIST("实时辅助"),
    @ApiModelProperty("离线辅助")
    OFFINE_ASSIST("离线辅助"),
    @ApiModelProperty("不参与")
    NO_ASSIST("不参与");

    private String desc;

    public String getDesc() {
        return desc;
    }

    CallAssistType(String desc) {
        this.desc = desc;
    }

    public static String findDescByCode(String code){
        for (CallAssistType type : CallAssistType.values()) {
            if(type.name().equals(code)){
                return type.getDesc();
            }
        }
        return null;
    }

    }
