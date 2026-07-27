package cn.caijiajia.collectioncore.domain.enums.aibot;

import lombok.Getter;

/**
 *  BPM审批枚举类型
 *  创建日期：2026/05/06
 *  作者：pf
 */
@Getter
public enum AiRobotBpmType {
    gray("gray", "版本灰度"),
    online("online", "版本上线"),
    offline("offline", "版本下线");

    private String code;

    private String desc;

    AiRobotBpmType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 获取对应版本状态
     * @param code version code
     * @return VersionStatus
     */
    public static AiRobotBpmType getEnum(String code) {
        for (AiRobotBpmType aiRobotVersionStatus : values()) {
            if (code.equals(aiRobotVersionStatus.getCode())) {
                return aiRobotVersionStatus;
            }
        }
        return null;
    }
}
