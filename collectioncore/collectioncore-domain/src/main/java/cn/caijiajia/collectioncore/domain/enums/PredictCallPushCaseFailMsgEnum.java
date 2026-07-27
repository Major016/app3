package cn.caijiajia.collectioncore.domain.enums;

import lombok.Getter;

@Getter
public enum PredictCallPushCaseFailMsgEnum {
    REPAY("已还款"),
    BLACKLIST("黑名单"),
    ROUND_STRATEGY("命中轮次策略"),
    STOP_STRATEGY("命中停催策略");

    private String desc;

    PredictCallPushCaseFailMsgEnum(String desc) {
        this.desc = desc;
    }
}
