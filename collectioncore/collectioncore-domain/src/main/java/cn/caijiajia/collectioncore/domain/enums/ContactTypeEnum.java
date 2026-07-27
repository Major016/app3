package cn.caijiajia.collectioncore.domain.enums;

import lombok.Getter;

@Getter
public enum ContactTypeEnum {

    SELF("本人(注册号码)",0),
    COMMON_CONTACT("一般联系人",1),
    EMERGENCY_CONTACT("紧急联系人",2);

    private String desc;

    private int sort;

    ContactTypeEnum(String desc, int sort) {
        this.desc = desc;
        this.sort = sort;
    }

    /**
     * 根据描述获取枚举
     * @param desc
     * @return
     */
    public static ContactTypeEnum getInstance(String desc){
        ContactTypeEnum[] values = ContactTypeEnum.values();
        for (ContactTypeEnum value : values) {
            if(value.getDesc().equals(desc)){
                return value;
            }
        }
        return null;
    }
}
