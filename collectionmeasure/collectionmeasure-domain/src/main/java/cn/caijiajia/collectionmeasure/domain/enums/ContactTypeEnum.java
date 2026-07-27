package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * @author sukailiang
 * @date 2023/09/08
 * description: 联系人类型枚举
 */
public enum ContactTypeEnum {

    BUSINESS_PERSONNEL("business", "业务联系人"),
    TECHNOLOGY_PERSONNEL("technology", "技术联系人"),
    SHANGWU_PERSONNEL("shangwu", "商务联系人"),
    CUSTOMER("customer", "售后/客服"),
    FINANCIAL_PERSONNEL("financial", "财务人员"),
    ADMINISTRATIVE_PERSONNEL("administrative", "行政人员"),
    LEGAL("legal", "法务"),
    OTHER("other", "其他");

    private final String code;
    private final String desc;

    ContactTypeEnum(String code, String desc) {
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
