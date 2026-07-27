package cn.fintecher.fplms.common.enums;

import lombok.Getter;

/**
 * 调解案件状态
 *
 * @author shijianpeng
 */
@Getter
public enum MedCaseStatus implements EnumMessage {
    /**
     * 已立案
     */
    FILING("FILING", "已立案"),
    /**
     * 结案审批中
     */
    RESOLVED_APPLYING("RESOLVED_APPLYING", "结案审批中"),
    /**
     * 已结案
     */
    RESOLVED("RESOLVED", "已结案"),
    /**
     * 已过期
     */
    EXPIRED("EXPIRED", "已过期"),
    ;

    /**
     * code
     */
    private final String code;
    /**
     * 描述
     */
    private final String desc;

    MedCaseStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
