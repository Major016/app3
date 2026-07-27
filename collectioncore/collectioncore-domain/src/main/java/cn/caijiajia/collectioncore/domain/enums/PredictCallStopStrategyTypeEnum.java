package cn.caijiajia.collectioncore.domain.enums;

import lombok.Getter;

@Getter
public enum PredictCallStopStrategyTypeEnum {
    STOP_PHONE("停呼电话"),STOP_CUSTOMER("停呼客户");

    private String desc;

    PredictCallStopStrategyTypeEnum(String desc) {
        this.desc = desc;
    }
}
