package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author
 * Created by ChenChang on 2018/6/27.
 * 电话码
 */
public enum PhoneStatus implements EnumMessage {
    //正常
    @ApiModelProperty("正常")
    NORMAL,
    @ApiModelProperty("空号")
    VACANT_NUMBER,
    @ApiModelProperty("停机")
    HALT,
    @ApiModelProperty("关机")
    POWER_OFF,
    @ApiModelProperty("未接")
    UNANSWERED,
    @ApiModelProperty("忙音")
    BUSY_TONE,
    @ApiModelProperty("短信呼")
    MSG_CALL,
    @ApiModelProperty("易主")
    CHANGE_OWNER,
    @ApiModelProperty("未知")
    UNKNOWN {
        @Override
        public String getMessageKey(Enum<?> e) {
            return "common.unknown";
        }
    }


}
