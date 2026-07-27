package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 调用场景枚举
 */
public enum CallSceneEnum implements EnumMessage{

    CUS_SCENE("cusScene", "工作台"),
    MULTI_CALL_SCENE("multiCallScene", "一键多呼"),
    ;

    String code;

    String desc;

    CallSceneEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
