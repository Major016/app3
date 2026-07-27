package cn.caijiajia.aresplus.dto.enums.negotiate;

import com.alibaba.excel.util.StringUtils;
import lombok.Getter;

/**
 * 协商还款状态(数禾租户)
 *
 * @author shijianpeng
 */
@Getter
public enum NegotiateRepaymentStatus {
    /**
     * 协商还款状态
     */
    INIT("INIT", "协商还款初始化", "审批中"),

    ARES_APPLY("ARES_APPLY", "ARES审批申请", "审批中"),
    // 跳过
    ARES_APPLY_SUCCESS("ARES_APPLY_SUCCESS", "ARES审批成功", "审批中"),
    ARES_APPLY_FAIL("ARES_APPLY_FAIL", "ARES审批失败", "失败"),
    BPM("BPM", "BPM审批申请", "审批中"),
    // 跳过
    BPM_SUCCESS("BPM_SUCCESS", "BPM审批成功", "处理中"),
    BPM_FAIL("BPM_FAIL", "BPM审批失败", "失败"),

    SMS_PUSH("SMS_PUSH", "短信推送", "协议签署中"),
    CONTRACT_SIGN("CONTRACT_SIGN", "协议签署成功", "处理中"),

    NOTARY_APPLY("NOTARY_APPLY", "赋强公证申请", "赋强公证签署中"),
    NOTARY_SUCCESS("NOTARY_SUCCESS", "赋强公证成功", "处理中"),
    NOTARY_EXCEPTION("NOTARY_EXCEPTION", "赋强公证异常", "赋强公证异常"),

    NEGOTIATE_APPLY("NEGOTIATE_APPLY", "协商还款申请", "处理中"),
    NEGOTIATE_SUCCESS("NEGOTIATE_SUCCESS", "协商还款成功", "成功"),
    NEGOTIATE_FAIL("NEGOTIATE_FAIL", "协商还款失败", "失败"),
    OVERTIME("OVERTIME", "协商还款超时", "失败"),

    REVOKE("REVOKE", "撤销", "撤销"),
    ;

    private final String code;
    private final String desc;
    private final String mergeDesc;

    NegotiateRepaymentStatus(String code, String desc, String mergeDesc) {
        this.code = code;
        this.desc = desc;
        this.mergeDesc = mergeDesc;
    }

    public static NegotiateRepaymentStatus getByCode(String code) {
        for (NegotiateRepaymentStatus item : NegotiateRepaymentStatus.values()) {
            if (item.getCode().equals(code)) {
                return item;
            }
        }
        return null;
    }

    public static String getDescByCode(String status) {
        NegotiateRepaymentStatus item = getByCode(status);
        if (item == null) {
            return StringUtils.EMPTY;
        }
        return item.getDesc();
    }

    public static String getMergeDescByCode(String status) {
        NegotiateRepaymentStatus item = getByCode(status);
        if (item == null) {
            return StringUtils.EMPTY;
        }
        return item.getMergeDesc();
    }

}
