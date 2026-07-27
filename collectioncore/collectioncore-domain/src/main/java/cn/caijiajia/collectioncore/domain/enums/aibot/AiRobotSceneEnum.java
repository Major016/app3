package cn.caijiajia.collectioncore.domain.enums.aibot;

/**
 * 文件名：AiRobotSceneEnum
 * 创建日期：2025/10/27
 * 作者：guorenjie
 */
public enum AiRobotSceneEnum {

    TRAINING(1,"陪练"),

    /**
     * 生效中：配置正在运行
     */
    OUTBOUND_CALL(2,"外呼"),

    TEXT(3,"文本");


    private final Integer code;
    private final String desc;

    AiRobotSceneEnum(Integer code, String desc) {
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
     * 根据code获取枚举
     *
     * @param code code
     * @return 枚举
     */
    public static AiRobotSceneEnum getEnum(Integer code) {
        for (AiRobotSceneEnum sceneEnum : values()) {
            if (sceneEnum.getCode().equals(code)) {
                return sceneEnum;
            }
        }
        return null;
    }
}
