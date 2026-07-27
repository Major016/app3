package cn.caijiajia.collectioncore.domain.enums.aisms;

import lombok.Getter;

/**
 * 交互式短信策略模板session会话过期类型
 * @author liuxiang2640
 * @date 2024/5/13
 */
@Getter
public enum AiSmsSessionTypeEnum {

    AI_SMS_SESSION_TYPE_ABSOLUTE("absolute","绝对时间"),

    AI_SMS_SESSION_TYPE_RELATIVE("relative","相对时间"),
    AI_SMS_SESSION_TYPE_RELATIVE_D("D","相对时间下的单位为天"),
    AI_SMS_SESSION_TYPE_RELATIVE_H("H","相对时间下的单位小时"),
    AI_SMS_SESSION_TYPE_RELATIVE_M("M","相对时间下的单位为分钟"),
    AI_SMS_SESSION_TYPE_RELATIVE_S("S","相对时间下的单位为秒");

    private final String field;
    private final String desc;


    public String getField() {
        return field;
    }

    public String getDesc() {
        return desc;
    }

    AiSmsSessionTypeEnum(String field, String desc) {
        this.field = field;
        this.desc = desc;
    }

    /**
     * getEnum
     * @param field  field
     * @return AiSmsSessionTypeEnum
     */
    public static AiSmsSessionTypeEnum getEnum(String field) {
        for (AiSmsSessionTypeEnum apiEnum : values()) {
            if (apiEnum.getField().equals(field)) {
                return apiEnum;
            }
        }
        return null;
    }
}
