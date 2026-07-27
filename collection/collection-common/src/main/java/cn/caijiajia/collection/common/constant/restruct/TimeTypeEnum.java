package cn.caijiajia.collection.common.constant.restruct;

import org.apache.commons.lang3.StringUtils;

/**
 * 时间类型枚举类
 */
public enum TimeTypeEnum {

    T0("t0", "当日"),
    TN("tn", "N日内");

    private String code;
    private String msg;

    private TimeTypeEnum(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public TimeTypeEnum parseByCode(String code) {
        if (StringUtils.isNotBlank(code)) {
            for (TimeTypeEnum temp : TimeTypeEnum.values()) {
                if (temp.getCode().equals(code.trim())) {
                    return temp;
                }
            }
        }
        return null;
    }

    public static String getMsgByCode(String code) {
        if (StringUtils.isNotBlank(code)) {
            for (TimeTypeEnum temp : TimeTypeEnum.values()) {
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
