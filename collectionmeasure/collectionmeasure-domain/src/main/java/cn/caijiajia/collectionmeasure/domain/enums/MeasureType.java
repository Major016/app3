package cn.caijiajia.collectionmeasure.domain.enums;

import lombok.Getter;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/7/14 15:07
 */
@Getter
public enum MeasureType {

    TRIAL("TRIAL","试跑"),

    PRODUCTION("PRODUCTION","实跑");

    private String code;

    private String desc;

    MeasureType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}


