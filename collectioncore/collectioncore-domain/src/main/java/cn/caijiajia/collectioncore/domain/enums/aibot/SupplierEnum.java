package cn.caijiajia.collectioncore.domain.enums.aibot;

/**
 * @author sukailiang
 * @date 2025/10/22
 * 供应商枚举
 */
public enum SupplierEnum {

    HECC("HECC", "数禾");
    private final String code;
    private final String desc;

    SupplierEnum(String code, String desc) {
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
     * 根据code获取枚举,当未找到对应code时返回亿讯枚举
     * @param code 编码
     * @return 枚举结果
     */
    public static SupplierEnum getDefaultByCode(String code) {

        for(SupplierEnum type : SupplierEnum.values()) {
            if(type.code.equals(code)) {
                return type;
            }
        }

        return HECC;
    }
}
