package cn.caijiajia.collection.common.constant.restruct;

import org.apache.commons.lang3.StringUtils;

/**
 * 性别枚举类
 */
public enum GenderEnum {

    MAN("527", "男"),
    WOMAN("528", "女");

    private String code;
    private String msg;

    private GenderEnum(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public GenderEnum parseByCode(String code) {
        if (StringUtils.isNotBlank(code)) {
            for (GenderEnum temp : GenderEnum.values()) {
                if (temp.getCode().equals(code.trim())) {
                    return temp;
                }
            }
        }
        return null;
    }

    public static String getMsgByCode(String code) {
        if (StringUtils.isNotBlank(code)) {
            for (GenderEnum temp : GenderEnum.values()) {
                if (temp.getCode().equals(code.trim())) {
                    return temp.getMsg();
                }
            }
        }
        return null;
    }

    public String getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
