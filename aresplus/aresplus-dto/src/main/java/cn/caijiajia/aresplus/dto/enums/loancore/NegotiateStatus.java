package cn.caijiajia.aresplus.dto.enums.loancore;

import lombok.Getter;

/**
 * @author shijianpeng
 */
@Getter
public enum NegotiateStatus {
    /**
     * 订单核心协商还款状态
     */
    C("C", "取消"),
    F("F", "失败"),
    S("S", "成功"),
    R("R", "撤销"),
    ;

    private final String code;
    private final String desc;

    NegotiateStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static NegotiateStatus getByCode(String code) {
        for (NegotiateStatus status : NegotiateStatus.values()) {
            if (code.equals(status.code)) {
                return status;
            }
        }
        return null;
    }
}