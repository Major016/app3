package cn.caijiajia.collection.common.constant.restruct;

import org.apache.commons.lang3.StringUtils;

/**
 * 催收业务动作枚举类
 */
public enum BussActionEnum {

    ENTER("ENTER", "入催"),
    GETOUT("GETOUT", "出催"),
    UPDATE("UPDATE", "更催"),
    STOP("STOP", "停催"),
    CONTINUE("CONTINUE", "复催");

    private String code;
    private String msg;

    private BussActionEnum(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public BussActionEnum parseByCode(String code) {
        if (StringUtils.isNotBlank(code)) {
            for (BussActionEnum temp : BussActionEnum.values()) {
                if (temp.getCode().equals(code.trim())) {
                    return temp;
                }
            }
        }
        return null;
    }

    public static String getMsgByCode(String code) {
        if (StringUtils.isNotBlank(code)) {
            for (BussActionEnum temp : BussActionEnum.values()) {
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
