package cn.caijiajia.collectioncore.domain.enums.aibot;

import lombok.Getter;

/**
 * 文件名：AiRobotStatusEnum
 * 创建日期：2025/10/27
 * 作者：guorenjie
 */
@Getter
public enum AiRobotStatus {

    INACTIVE(1,"未生效"),

    /**
     * 生效中：配置正在运行
     */
    ACTIVE(2,"生效中"),

    /**
     * 已下线：配置已停用
     */
    OFFLINE(3,"已下线");

    private final Integer code;
    private final String desc;

    AiRobotStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据code获取枚举
     *
     * @param code code
     * @return 枚举
     */
    public static AiRobotStatus getEnum(Integer code) {
        for (AiRobotStatus statusEnum : values()) {
            if (statusEnum.getCode().equals(code)) {
                return statusEnum;
            }
        }
        return null;
    }
}
