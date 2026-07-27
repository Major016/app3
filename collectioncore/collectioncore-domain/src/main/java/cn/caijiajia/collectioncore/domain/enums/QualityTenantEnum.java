package cn.caijiajia.collectioncore.domain.enums;

/**
 * 质检业务线枚举
 * @author sukailiang
 * @date 2025/08/26
 */
public enum QualityTenantEnum {

    POST_LOAN("postLoan", "贷后"),
    ELECTRIC_PIN("electricPin", "电销"),
    SERVICE("service", "客服"),
    MANUAL_AUDIT("manualAudit", "人审");

    private final String code;
    private final String desc;

    QualityTenantEnum(String code, String desc) {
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
