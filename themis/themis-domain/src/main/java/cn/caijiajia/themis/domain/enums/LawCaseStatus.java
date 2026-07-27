package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * 法诉案件状态
 *
 * @author shijianpeng
 */
@Getter
public enum LawCaseStatus {
    /**
     * 法诉案件状态
     */
    INIT("INIT", "初始化"),
    /**
     * To be entrust law case status.
     */
    TO_BE_ENTRUST("TO_BE_ENTRUST", "待委案"),
    /**
     * To send transfer msg law case status.
     */
    TO_SEND_TRANSFER_MSG("TO_SEND_TRANSFER_MSG", "待发送债转短信"),
    /**
     * Entrusted law case status.
     */
    ENTRUSTED("ENTRUSTED", "委案中"),
    /**
     * Leave applying law case status.
     */
    LEAVE_APPLYING("LEAVE_APPLYING", "留案审批中"),
    /**
     * To send buy back msg law case status.
     */
    TO_SEND_BUY_BACK_MSG("TO_SEND_BUY_BACK_MSG", "待发送回购短信"),
    /**
     * Recycle law case status.
     */
    RECYCLE("RECYCLE", "已回收"),
    /**
     * Eliminate law case status.
     */
    ELIMINATE("ELIMINATE", "已剔除"),
    /**
     * Square law case status.
     */
    SQUARE("SQUARE", "已结清"),
    ;

    private final String code;
    private final String desc;

    LawCaseStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets by code.
     *
     * @param code the code
     * @return the by code
     */
    public static LawCaseStatus getByCode(String code) {
        for (LawCaseStatus value : LawCaseStatus.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

    /**
     * Gets by code.
     *
     * @param code the code
     * @return String
     */
    public static String getDescByCode(String code) {
        LawCaseStatus lawCaseStatus = getByCode(code);
        if (lawCaseStatus == null) {
            return null;
        }
        return lawCaseStatus.getDesc();
    }

}
