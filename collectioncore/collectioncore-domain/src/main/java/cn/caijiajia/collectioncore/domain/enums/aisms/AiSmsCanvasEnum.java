package cn.caijiajia.collectioncore.domain.enums.aisms;

import lombok.Getter;

/**
 * 经营计划枚举
 * @author pengfeng
 * @date 2024/5/11 11:30
 */
@Getter
public enum AiSmsCanvasEnum {
    /**
     * 经营计划上线状态
     */
    AI_SMS_CANVAS_ONLINE("ONLINE","相对时间"),

    /**
     * 经营计划上线状态
     */
    AI_SMS_CANVAS_TESTING("TESTING","验证"),

    /**
     * 经营计划上线状态
     */
    AI_SMS_CANVAS_APPROVE("APPROVE","草稿"),

    /**
     * 经营计划下线状态
     */
    AI_SMS_CANVAS_OFFLINE("OFFLINE","经营计划下线状态");


    private final String field;
    private final String desc;

    AiSmsCanvasEnum(String field, String desc) {
        this.field = field;
        this.desc = desc;
    }

    /**
     * getEnum
     * @param field field
     * @return AiSmsCanvasEnum
     */
    public static AiSmsCanvasEnum getEnum(String field) {
        for (AiSmsCanvasEnum apiEnum : values()) {
            if (apiEnum.getField().equals(field)) {
                return apiEnum;
            }
        }
        return null;
    }
}
