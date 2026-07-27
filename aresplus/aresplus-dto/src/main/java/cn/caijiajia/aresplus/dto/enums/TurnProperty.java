package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

public enum TurnProperty implements EnumMessage {

    @ApiModelProperty("协催")
    ASSIST,
    @ApiModelProperty("主催")
    MAJOR;

    public static TurnProperty findByKey(String key) {
        switch (key) {
            case "ASSIST":
                return TurnProperty.ASSIST;
            case "MAJOR":
                return TurnProperty.MAJOR;
            default:
                return TurnProperty.ASSIST;
        }
    }
}
