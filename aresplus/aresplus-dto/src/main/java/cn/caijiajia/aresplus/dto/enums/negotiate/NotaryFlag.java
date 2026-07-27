package cn.caijiajia.aresplus.dto.enums.negotiate;

import lombok.Getter;

/**
 * 赋强公证标识
 *
 * @author shijianpeng
 */
@Getter
public enum NotaryFlag {
    /**
     * 赋强公证标识
     */
    NO_NOTARY(0, "无赋强公证"),
    WAIT(1, "待签署赋强公证"),
    NOTARY_ING(2, "赋强公证中"),
    SIGN(3, "已签署赋强公证"),
    FAIL(4, "赋强公证签署失败"),
    ;

    private final Integer code;
    private final String desc;

    NotaryFlag(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
