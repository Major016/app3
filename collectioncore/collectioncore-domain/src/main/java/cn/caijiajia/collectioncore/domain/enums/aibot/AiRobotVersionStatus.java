package cn.caijiajia.collectioncore.domain.enums.aibot;

import lombok.Getter;

/**
 * 陪练任务状态枚举
 */
@Getter
public enum AiRobotVersionStatus {
    INIT(1, "初始化"),
    IN_TEST(2, "测试中"),
    IN_APPROVE(3, "审批中"),
    APPROVE_FAIL(4, "审批失败"),
    EFFECTIVE(5, "生效中"),
    OFFLINE(6, "已下线"),
    GRAY_RELEASE(7, "灰度中");

    private Integer code;

    private String desc;

    AiRobotVersionStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 获取对应版本状态
     * @param code version code
     * @return VersionStatus
     */
    public static AiRobotVersionStatus getEnum(Integer code) {
        for (AiRobotVersionStatus aiRobotVersionStatus : values()) {
            if (code.equals(aiRobotVersionStatus.getCode())) {
                return aiRobotVersionStatus;
            }
        }
        return null;
    }
}
