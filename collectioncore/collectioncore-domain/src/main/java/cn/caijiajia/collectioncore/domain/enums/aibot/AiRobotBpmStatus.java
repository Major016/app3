package cn.caijiajia.collectioncore.domain.enums.aibot;

import lombok.Getter;

/**
 * BPM审批状态枚举
 * <p>
 * 对应 ai_robot_bpm_log 表的 status 字段。
 * </p>
 *
 * @author claude
 * @date 2026/05/09
 */
@Getter
public enum AiRobotBpmStatus {

    APPROVING(3, "审批中"),
    APPROVE_FAILED(4, "审批失败"),
    APPROVE_SUCCESS(5, "审批成功");

    private final int code;
    private final String desc;

    AiRobotBpmStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据 code 获取枚举
     *
     * @param code 状态码
     * @return 对应枚举，不存在返回 null
     */
    public static AiRobotBpmStatus getEnum(Integer code) {
        if (code == null) {
            return null;
        }
        for (AiRobotBpmStatus status : values()) {
            if (code == status.getCode()) {
                return status;
            }
        }
        return null;
    }
}
