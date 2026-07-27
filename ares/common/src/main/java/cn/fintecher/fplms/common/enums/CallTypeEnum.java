package cn.fintecher.fplms.common.enums;

import lombok.Getter;

/**
 * 呼叫类型枚举
 * @author xiongzixuan
 */
@Getter
public enum CallTypeEnum implements EnumMessage{

    /**
     * 呼入
     */
    INBOUND("2","呼入"),
    /**
     * 呼出
     */
    OUTBOUND("3","呼出"),
    /**
     * 工作手机呼入
     */
    WORK_PHONE_INBOUND("4","工作手机呼入"),

    /**
     * 工作手机外呼
     */
    WORK_PHONE_OUTBOUND("5","工作手机外呼"),

    /**
     * 客服转接
     */
    CUSTOMER_TRANSFER_INBOUND("6","客服转接"),
    /**
     * 手工拨号
     */
    MANUAL_OUTBOUND("7","手工拨号"),
    /**
     * 一键多呼
     */
    MULTI_OUTBOUND("8","一键多呼"),
    /**
     * 预测外呼
     */
    PREDICT_OUTBOUND("9","预测外呼"),

    /**
     * 智能推荐外呼
     */
    RECOMMEND_OUTBOUND("10","智能推荐外呼");

    private String code;

    private String desc;

    CallTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
