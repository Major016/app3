package cn.caijiajia.collection.common.constant.restruct;

import org.apache.commons.lang3.StringUtils;

/**
 * 业务类型枚举类
 */
public enum ActionTypeEnum {

    REMINDER("reminder", "提醒"),
    CUISHOU("cuishou", "催收");

    private String code;
    private String msg;

    private ActionTypeEnum(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public ActionTypeEnum parseByCode(String code) {
        if (StringUtils.isNotBlank(code)) {
            for (ActionTypeEnum temp : ActionTypeEnum.values()) {
                if (temp.getCode().equals(code.trim())) {
                    return temp;
                }
            }
        }
        return null;
    }

    public static String getMsgByCode(String code) {
        if (StringUtils.isNotBlank(code)) {
            for (ActionTypeEnum temp : ActionTypeEnum.values()) {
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
