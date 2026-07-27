package cn.fintecher.fplms.common.enums;

/**
 * 减免规则状态
 *
 * @author shijianpeng
 */
public enum ReductionRuleStatus implements EnumMessage {
    /**
     * 停用
     */
    DISABLED(0, "停用"),
    /**
     * 启用
     */
    ENABLED(1, "启用");

    private final Integer code;
    private final String desc;

    ReductionRuleStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
