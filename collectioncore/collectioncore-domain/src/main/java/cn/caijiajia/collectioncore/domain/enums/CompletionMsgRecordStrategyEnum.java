package cn.caijiajia.collectioncore.domain.enums;

import lombok.Getter;

@Getter
public enum CompletionMsgRecordStrategyEnum {
    /**
     * 通过taskId补偿(15分钟之前)
     */
    BY_TASK_ID_15("completionMsgRecordByTaskIdStrategyImpl"),

    /**
     * 通过taskId补偿(24小时小时之前)
     */
    BY_TASK_ID_24("completionMsgByTaskIdStrategyImpl");


    private String beanName;

    CompletionMsgRecordStrategyEnum(String beanName){
        this.beanName=beanName;
    }
}
