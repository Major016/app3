package cn.caijiajia.aresplus.dto.enums;

import lombok.Getter;

/**
 * 呼叫类型枚举
 *
 * @author xiongzixuan
 */
@Getter
public enum CallTypeEnum implements EnumMessage {
    /**
     * 呼入
     */
    UNKNOWN("0", "未知"),
    /**
     * 内部呼叫
     */
    INNER("1", "内部呼叫"),
    /**
     * 呼入
     */
    INBOUND("2", "呼入"),
    /**
     * 呼出
     */
    OUTBOUND("3", "呼出"),
    /**
     * 工作手机呼入
     */
    WORK_PHONE_INBOUND("4", "定制化手机呼入"),
    /**
     * 工作手机外呼
     */
    WORK_PHONE_OUTBOUND("5", "定制化手机外呼"),
    /**
     * 客服转接
     */
    CUSTOMER_TRANSFER_INBOUND("6", "客服转接"),
    /**
     * 手工拨号
     */
    MANUAL_OUTBOUND("7", "手工拨号"),
    /**
     * 一键多呼
     */
    MULTI_OUTBOUND("8", "一键多呼"),
    /**
     * 预测外呼
     */
    PREDICT_OUTBOUND("9", "预测外呼"),
    /**
     * 智能推荐外呼
     */
    RECOMMEND_OUTBOUND("10", "智能推荐外呼"),
    /**
     * 客服咨询
     */
    CUSTOMER_CONSULT("20", "客服咨询"),
    /**
     * 历史脏数据
     */
    HISTORY_DATA("-9", "历史脏数据"),
    ;

    private String code;

    private String desc;

    CallTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据code获取描述
     *
     * @param code code
     * @return CallTypeEnum
     */
    public static CallTypeEnum getByCode(String code) {
        for (CallTypeEnum callTypeEnum : CallTypeEnum.values()) {
            if (callTypeEnum.getCode().equals(code)) {
                return callTypeEnum;
            }
        }
        return null;
    }
}
