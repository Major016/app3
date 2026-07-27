package cn.caijiajia.collectioncore.domain.enums;

/**
 * {
 *   "PHONE_TYPE_REGISTER_PHONE":"本人",
 *   "PHONE_TYPE_CONTACTS_1":"紧急联系人",
 *   "PHONE_TYPE_CONTACTS_2":"一般联系人",
 *   "PHONE_TYPE_CONTACTS_3":"第三联系人",
 *   "PHONE_TYPE_CONTACTS_4":"第四联系人",
 *   "PHONE_TYPE_CONTACTS_OTHER":"其他联系人"
 * }
 * @author andone1024
 */

public enum AiTaskOutboundObjectTypeEnum {
    PHONE_TYPE_REGISTER_PHONE("PHONE_TYPE_REGISTER_PHONE", "本人"),
    PHONE_TYPE_CONTACTS_1("PHONE_TYPE_CONTACTS_1","紧急联系人"),
    PHONE_TYPE_CONTACTS_2("PHONE_TYPE_CONTACTS_2","一般联系人"),
    PHONE_TYPE_CONTACTS_3("PHONE_TYPE_CONTACTS_3","第三联系人"),
    PHONE_TYPE_CONTACTS_4("PHONE_TYPE_CONTACTS_4","第四联系人"),
    PHONE_TYPE_CONTACTS_OTHER("PHONE_TYPE_CONTACTS_OTHER","其他联系人");

    private final String code;
    private final String desc;

    AiTaskOutboundObjectTypeEnum(String code, String value) {
        this.code = code;
        this.desc = value;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static AiTaskOutboundObjectTypeEnum getInstance(String code){
        AiTaskOutboundObjectTypeEnum[] values = AiTaskOutboundObjectTypeEnum.values();
        for (AiTaskOutboundObjectTypeEnum value : values) {
            if(value.getCode().equals(code)){
                return value;
            }
        }
        return PHONE_TYPE_CONTACTS_OTHER;
    }
}
