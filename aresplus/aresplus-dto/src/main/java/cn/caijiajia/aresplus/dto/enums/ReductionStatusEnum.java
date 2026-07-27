package cn.caijiajia.aresplus.dto.enums;

import lombok.Getter;

/**
 * 减免状态
 *
 * @author atsjp
 */
@Getter
public enum ReductionStatusEnum {
    // 废弃状态，后续迭代请勿使用-start
    @Deprecated
    ARES_APPLY_WAIT("ARES_APPLY_WAIT", "ares审批待发起"),
    @Deprecated
    ARES_OVERDUE("ARES_OVERDUE", "ares审批过期"),
    @Deprecated
    APPLY_WAIT("APPLY_WAIT", "待发起"),
    @Deprecated
    APPLY_EXP("APPLY_EXP", "发起异常"),
    @Deprecated
    BPM_APPROVED_OVERDUE("BPM_APPROVED_OVERDUE", "BPM审批过期"),
    // 废弃状态，后续迭代请勿使用-end

    /**
     * 减免状态
     */
    ARES_PENDING("ARES_PENDING", "ARES审批中"),
    ARES_REJECT("ARES_REJECT", "ARES审批拒绝"),

    APPLIED("APPLIED", "已发起"),
    APPLIED_FAIL("APPLIED_FAIL", "发起失败"),

    BPM_APPROVED_WAIT("BPM_APPROVED_WAIT", "BPM审批通过待调账"),
    BPM_APPROVAL_FAIL("BPM_APPROVAL_FAIL", "BPM审批不通过"),

    NOTARY_WAIT("NOTARY_WAIT", "赋强协议待签署"),
    NOTARY_APPLY("NOTARY_APPLY", "赋强协议签署中"),
    NOTARY_EXCEPTION("NOTARY_EXCEPTION", "赋强公证异常"),
    NOTARY_SUCCESS("NOTARY_SUCCESS", "赋强公证发起成功"),

    SUCCESS("SUCCESS", "减免成功"),
    FAIL("FAIL", "减免失败"),
    PART_SUCCESS("PART_SUCCESS", "部分成功"),
    ;

    final String code;
    final String desc;

    ReductionStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
