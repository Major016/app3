package cn.caijiajia.collectioncore.domain.enums;


/**
 * AiCallTenantEnum
 * @author liuxiang2640
 * @date 2024/09/04
 */
public enum AiCallTenantEnum {

    DH( "贷后"),
    DX( "电销");

    private final String tenantDesc;

    AiCallTenantEnum(String tenantDesc) {
        this.tenantDesc = tenantDesc;
    }

    public String getDesc() {
        return tenantDesc;
    }
}
