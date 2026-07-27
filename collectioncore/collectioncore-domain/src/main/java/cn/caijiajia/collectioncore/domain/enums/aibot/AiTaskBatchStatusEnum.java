package cn.caijiajia.collectioncore.domain.enums.aibot;

import lombok.Getter;

/**
 * 陪练任务批次状态枚举
 * 文件名：AiTaskBatchStatusEnum
 * 创建日期：2025/10/22
 * 作者：sukailiang
 */
@Getter
public enum AiTaskBatchStatusEnum {
    WAIT(1, "待开始"),
    IN_OPERATION(2, "运行中"),
    SUSPENDED(3, "暂停中"),
    FINISH(4, "已完成"),
    NO_FINISH(5, "未完成");

    private Integer code;

    private String desc;

    AiTaskBatchStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}