package cn.caijiajia.collection.common.constant.restruct;

import org.apache.commons.lang3.StringUtils;

/**
 * 数据推送状态枚举类
 */
public enum PushStatusEnum {

    INIT("INIT", "待推送"),
    PUSHING("PUSHING", "推送中"),
    EXCEPTION("EXCEPTION", "推送异常"),
    MOCK_FINISH("MOCK_FINISH", "MOCK推送完成"),
    FINISH("FINISH", "推送完成");

    private String code;
    private String msg;

    private PushStatusEnum(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public PushStatusEnum parseByCode(String code) {
        if (StringUtils.isNotBlank(code)) {
            for (PushStatusEnum temp : PushStatusEnum.values()) {
                if (temp.getCode().equals(code.trim())) {
                    return temp;
                }
            }
        }
        return null;
    }

    public static String getMsgByCode(String code) {
        if (StringUtils.isNotBlank(code)) {
            for (PushStatusEnum temp : PushStatusEnum.values()) {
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
