package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * IssueTypeEnum：发放类型枚举
 * 发放类型 1-达成即发放,2-达成后人工审核
 *
 * @author qiumingli
 */
public enum IssueTypeEnum {
    /**
     * 达成即发放
     */
    AUTO("1", "达成即发放"),
    /**
     * 达成后人工审核
     */
    MANUAL("2", "达成后人工审核"),
    ;

    private final String code;
    private final String desc;

    IssueTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    /**
     * 根据code获取枚举
     *
     * @param code code
     * @return JobNameEnum
     */
    public static IssueTypeEnum getByCode(String code) {
        for (IssueTypeEnum value : IssueTypeEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
