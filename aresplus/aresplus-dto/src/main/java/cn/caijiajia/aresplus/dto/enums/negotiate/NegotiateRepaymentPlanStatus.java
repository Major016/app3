package cn.caijiajia.aresplus.dto.enums.negotiate;

import com.alibaba.excel.util.StringUtils;
import lombok.Getter;

/**
 * @author shijianpeng
 */
@Getter
public enum NegotiateRepaymentPlanStatus {
    /**
     * NegotiateRepaymentPlanStatus
     */
    U("U", "未到期"),
    X("X", "未到期还款"),
    S("S", "结清"),
    ;

    private final String code;
    private final String desc;

    NegotiateRepaymentPlanStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static NegotiateRepaymentPlanStatus getByCode(String code) {
        for (NegotiateRepaymentPlanStatus item : NegotiateRepaymentPlanStatus.values()) {
            if (item.getCode().equals(code)) {
                return item;
            }
        }
        return null;
    }

    public static String getDescByCode(String status) {
        NegotiateRepaymentPlanStatus item = getByCode(status);
        if (item == null) {
            return StringUtils.EMPTY;
        }
        return item.getDesc();
    }
}
