package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * The enum Law batch status.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/5
 */
@Getter
public enum LawBatchStatus {
    /**
     * 批次状态
     */
    TO_BE_ENTRUST("TO_BE_ENTRUST", "待委案"),
    /**
     * Entrusted applying law batch status.
     */
    ENTRUSTED_APPLYING("ENTRUSTED_APPLYING", "委案审批中"),
    /**
     * To send transfer msg law batch status.
     */
    TO_SEND_TRANSFER_MSG("TO_SEND_TRANSFER_MSG", "待发送债转短信"),
    /**
     * Entrusted law batch status.
     */
    ENTRUSTED("ENTRUSTED", "委案中"),
    /**
     * To send buy back msg law batch status.
     */
    TO_SEND_BUY_BACK_MSG("TO_SEND_BUY_BACK_MSG", "待发送回购短信"),
    /**
     * Recycle law batch status.
     */
    RECYCLE("RECYCLE", "已回收"),
    ;

    private final String code;
    private final String desc;

    LawBatchStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets by name.
     *
     * @param name the name
     * @return the by name
     */
    public static LawBatchStatus getByName(String name) {
        for (LawBatchStatus value : LawBatchStatus.values()) {
            if (value.name().equals(name)) {
                return value;
            }
        }
        return null;
    }
}
