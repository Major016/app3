package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * TenantCodeEnum：租户枚举
 *
 * @author qiumingli
 */
public enum TenantCodeEnum {
    /**
     * 常驻
     */
    DH("DH", "贷后"),
    /**
     * 赛季
     */
    DX("DX", "电销"),
    ;

    private final String code;
    private final String desc;

    TenantCodeEnum(String code, String desc) {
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
    public static TenantCodeEnum getByCode(String code) {
        for (TenantCodeEnum value : TenantCodeEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
