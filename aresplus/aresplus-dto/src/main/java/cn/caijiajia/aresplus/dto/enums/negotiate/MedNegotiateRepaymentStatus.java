package cn.caijiajia.aresplus.dto.enums.negotiate;

import com.alibaba.excel.util.StringUtils;
import lombok.Getter;

/**
 * 协商还款状态(调解租户)
 *
 * @author shijianpeng
 */
@Getter
public enum MedNegotiateRepaymentStatus {
    /**
     * 审批中
     */
    ARES_APPLY("ARES_APPLY", "审批中"),
    /**
     * 审批拒绝
     */
    ARES_APPLY_FAIL("ARES_APPLY_FAIL", "审批拒绝"),
    /**
     * 还款中
     */
    REPAYMENT_IN_PROGRESS("REPAYMENT_IN_PROGRESS", "还款中"),
    /**
     * 已结清
     */
    SETTLED("SETTLED", "已结清"),
    ;

    private final String code;
    private final String desc;

    MedNegotiateRepaymentStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据code查询
     *
     * @param code code
     * @return MedNegotiateRepaymentStatus
     */
    public static MedNegotiateRepaymentStatus getByCode(String code) {
        for (MedNegotiateRepaymentStatus item : MedNegotiateRepaymentStatus.values()) {
            if (item.getCode().equals(code)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 根据code查询描述
     *
     * @param status status
     * @return String
     */
    public static String getDescByCode(String status) {
        MedNegotiateRepaymentStatus item = getByCode(status);
        if (item == null) {
            return StringUtils.EMPTY;
        }
        return item.getDesc();
    }


}
