package cn.caijiajia.collectionmeasure.domain.enums;

import lombok.Getter;

/**
 * 任务类型
 *
 * @author shijianpeng
 */
@Getter
public enum MeasureTaskType {
    TRIAL("TRIAL", "试算"),
    REAL("REAL", "实跑"),
    ;

    private final String code;
    private final String desc;

    MeasureTaskType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
