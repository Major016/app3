package cn.caijiajia.collectionmeasure.domain.enums;

import lombok.Getter;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/7/14 15:07
 */

@Getter
public enum MeasureTaskStatus {
    /**
     * 任务状态
     */
    INIT("INIT", "初始化"),
    PROCESSING("PROCESSING", "处理中"),
    SUCCESS("SUCCESS", "成功"),
    FAIL("FAIL", "失败");

    private final String code;

    private final String desc;

    MeasureTaskStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}


