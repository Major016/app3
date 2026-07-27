package cn.caijiajia.aresplus.dto.enums.negotiate;

import lombok.Getter;

/**
 * 赋强公证重试类型
 *
 * @author shijianpeng
 */
@Getter
public enum NegotiateRepaymentNotaryRetryType {
    /**
     * 赋强公证重试类型
     */
    RETRY("RETRY", "重试"),
    SET_FAIL("SET_FAIL", "设置失败"),
    ;

    private final String code;
    private final String desc;

    NegotiateRepaymentNotaryRetryType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
