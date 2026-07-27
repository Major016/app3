package cn.caijiajia.collectioncore.domain.enums;

/**
 * 联系人排序枚举
 */
public enum ContactOrderEnum {
    PHONE_TYPE_CONTACTS_1("PHONE_TYPE_CONTACTS_1",1),
    PHONE_TYPE_CONTACTS_2("PHONE_TYPE_CONTACTS_2", 2),
    PHONE_TYPE_CONTACTS_3("PHONE_TYPE_CONTACTS_3", 3),
    PHONE_TYPE_CONTACTS_4("PHONE_TYPE_CONTACTS_4", 4);

    private final String code;
    private final int order;

    ContactOrderEnum(String code, int order) {
        this.code = code;
        this.order = order;
    }

    public String getCode() {
        return code;
    }

    public int getOrder() {
        return order;
    }


    /**
     * 如果找到匹配的枚举实例，则返回该实例；否则返回null
     *
     * @param code 代表ContactOrderEnum的代码字符串
     * @return 匹配的ContactOrderEnum实例，如果找不到则返回null
     */
    public static ContactOrderEnum getInstance(String code){
        ContactOrderEnum[] values = ContactOrderEnum.values();
        for (ContactOrderEnum value : values) {
            if(value.getCode().equals(code)){
                return value;
            }
        }
        return null;
    }

    /**
     * 根据排序获取对应的联系人枚举实例
     *
     * @param order 排序，用于查找对应的联系人排序枚举实例
     * @return 如果找到对应的枚举实例，则返回该实例；否则返回null
     */
    public static ContactOrderEnum getInstance(int order){
        ContactOrderEnum[] values = ContactOrderEnum.values();
        for (ContactOrderEnum value : values) {
            if(value.getOrder() == order){
                return value;
            }
        }
        return null;
    }
}
