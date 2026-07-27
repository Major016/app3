package cn.caijiajia.collection.constant;

/**
 * 联系人关系类型
 *
 * @author shijianpeng
 */
public enum ContactRelationEnum {
    /**
     * 本人(注册号码)
     */
    SELF_REGISTRATION_NUMBER("本人(注册号码)"),
    URGENT_CONTACT("紧急联系人"),
    GENERAL_CONTACT("一般联系人"),
    THE_THIRD_CONTACT("第三联系人"),
    THE_FOURTH_CONTACTS("第四联系人");

    private final String code;

    ContactRelationEnum(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
