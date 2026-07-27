package cn.caijiajia.aresplus.dto.enums.person;

import lombok.Getter;

/**
 * @author shijianpeng
 */
@Getter
public enum PhoneType {
    /**
     * 本人
     */
    PHONE_TYPE_REGISTER_PHONE("PHONE_TYPE_REGISTER_PHONE", "本人");

    private final String code;
    private final String desc;

    PhoneType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
