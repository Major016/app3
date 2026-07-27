package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 案件属性  主催、协催
 *
 * @Author: chenyuhu
 * @Date: 2021/6/15 11:34
 * @Description:
 */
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
