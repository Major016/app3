package cn.caijiajia.collectioncore.domain.enums.aibot;

import lombok.Getter;

/**
 * 陪练任务明细状态枚举
 * 文件名：AiTaskDetailEnum
 * 创建日期：2025/10/28
 * 作者：sukailiang
 */
@Getter
public enum AiTaskDetailEnum {
    IN_OPERATION(1, "运行中"),
    FINISH(2, "已完成"),
    NO_FINISH(3, "未完成");

    private Integer code;

    private String desc;

    AiTaskDetailEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}