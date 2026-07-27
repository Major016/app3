package cn.caijiajia.collectioncore.domain.enums;

import lombok.Getter;

/**
 * @author xiongzixuan.
 * @date 2021/9/25.
 */
@Getter
public enum CompletionCallRecordStrategyEnum {

    /**
     * 通过callId补偿
     */
    BY_CALL_ID("completionCallRecordByCallIdStrategyImpl"),
    /**
     * 通过日前补偿
     */
    BY_DATE("completionCallRecordByDateStrategyImpl");

    private String beanName;

    CompletionCallRecordStrategyEnum(String beanName) {
        this.beanName = beanName;
    }
}
