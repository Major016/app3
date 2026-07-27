package cn.caijiajia.collectioncore.domain.enums.aibot;

import lombok.Getter;

/**
 * 文件名：AiRobotbusinessTypeEnum
 * 创建日期：2025/10/27
 * 作者：guorenjie
 * 描述：业务类型枚举
 */
@Getter
public enum AiRobotbusinessTypeEnum {
    DX_CSJ("DXCSJ","促首借"),
    DX_CSW("DXCSW","促申完"),
    DX_CFJ("DXCFJ","促复借");

    private final String field;
    private final String desc;

    AiRobotbusinessTypeEnum(String field, String desc) {
        this.field = field;
        this.desc = desc;
    }

    /**
     * 根据field获取枚举
     *
     * @param field 参数
     * @return 枚举
     */
    public static AiRobotbusinessTypeEnum getEnum(String field) {
        for (AiRobotbusinessTypeEnum businessTypeEnum : values()) {
            if (businessTypeEnum.getField().equals(field)) {
                return businessTypeEnum;
            }
        }
        return null;
    }

    /**
     * 根据desc获取枚举
     *
     * @param desc 描述
     * @return 枚举
     */
    public static AiRobotbusinessTypeEnum getEnumByDesc(String desc) {
        for (AiRobotbusinessTypeEnum businessTypeEnum : values()) {
            if (businessTypeEnum.getDesc().equals(desc)) {
                return businessTypeEnum;
            }
        }
        return null;
    }
}
