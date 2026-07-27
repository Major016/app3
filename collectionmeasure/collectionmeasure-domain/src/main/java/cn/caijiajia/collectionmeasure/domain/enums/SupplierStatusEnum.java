package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * @author sukailiang
 * @date 2023/09/08
 * description: 供应商状态枚举
 */
public enum SupplierStatusEnum {

    COMMUNICATION("communication", "沟通"),
    COOPERATION("cooperation", "合作"),
    REORGANIZE("reorganize", "整顿"),
    TERMINATE("terminate", "终止");

    private final String code;
    private final String desc;

    SupplierStatusEnum(String code, String desc) {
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
