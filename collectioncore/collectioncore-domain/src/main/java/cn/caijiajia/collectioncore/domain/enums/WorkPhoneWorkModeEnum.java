package cn.caijiajia.collectioncore.domain.enums;


/**
 * WorkPhoneWorkModeEnum工作模式枚举
 * @author andone1024
 * AOCHUANG:工作手机|AOCHUANG_CLOUD:云手机
 */
public enum WorkPhoneWorkModeEnum {


    AOCHUANG( "工作手机"),
    AOCHUANG_CLOUD( "云手机");

    private final String desc;

    WorkPhoneWorkModeEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
