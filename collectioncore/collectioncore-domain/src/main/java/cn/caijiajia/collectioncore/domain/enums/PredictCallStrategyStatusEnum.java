package cn.caijiajia.collectioncore.domain.enums;

import lombok.Getter;

@Getter
public enum PredictCallStrategyStatusEnum {

    /**
     * 启用
     */
    ENABLED("启用"),
    /**
     * 禁用
     */
    DISABLED("禁用");

    private String desc;

    PredictCallStrategyStatusEnum(String desc) {
        this.desc = desc;
    }
}
