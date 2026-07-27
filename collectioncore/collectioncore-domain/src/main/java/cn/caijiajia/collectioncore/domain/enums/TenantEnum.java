package cn.caijiajia.collectioncore.domain.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2025/06/18 16:05
 */
public enum TenantEnum {

    TENANT_DX("DX", "电销"),
    TENANT_DH("DH", "贷后"),
    TENANT_KF("KF", "客服");

    private final String code;
    private final String desc;

    private static final Map<String, TenantEnum> CODE_MAP = Arrays.stream(values())
            .collect(Collectors.toMap(TenantEnum::getCode, Function.identity()));

    TenantEnum(String code, String desc) {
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
     * 根据 code 获取枚举实例
     *
     * @param code 租户代码，不能为 null
     * @return 对应的枚举实例，如果不存在返回 null
     */
    public static TenantEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        return CODE_MAP.get(code);
    }
}
