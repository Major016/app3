package cn.caijiajia.collectioncore.domain.enums.aibot;

import lombok.Getter;

/**
 * 陪练任务状态枚举
 * 文件名：AiTaskStatusEnum
 * 创建日期：2025/10/22
 * 作者：sukailiang
 */
@Getter
public enum AiTaskStatusEnum {
    WAIT(1, "待开始"),
    IN_OPERATION(2, "运行中"),
    SUSPENDED(3, "暂停中"),
    OVER(4, "已结束");

    private Integer code;

    private String desc;

    AiTaskStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}