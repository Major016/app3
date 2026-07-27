package cn.fintecher.fplms.service.service.enums;

/**
 * 登录状态
 *
 * @author shijianpeng
 */
public enum LoginStatus {
    /**
     * 成功
     */
    SUC("0", "成功"),
    /**
     * 失败
     */
    FAIL("1", "失败"),
    ;

    private final String code;
    private final String desc;

    LoginStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}

