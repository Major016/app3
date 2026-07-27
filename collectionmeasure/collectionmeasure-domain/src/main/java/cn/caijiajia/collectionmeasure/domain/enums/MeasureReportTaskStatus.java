package cn.caijiajia.collectionmeasure.domain.enums;

import lombok.Getter;

/**
 * @author qiumingli
 * @version 1.0
 */

@Getter
public enum MeasureReportTaskStatus {
    /**
     * 任务状态
     */
    INIT("INIT", "初始化"),
    PROCESSING("PROCESSING", "处理中"),
    SUCCESS("SUCCESS", "成功"),
    FAIL("FAIL", "失败");

    private final String code;

    private final String desc;

    MeasureReportTaskStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}


