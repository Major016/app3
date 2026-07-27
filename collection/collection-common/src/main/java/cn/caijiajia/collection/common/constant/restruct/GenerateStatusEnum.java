package cn.caijiajia.collection.common.constant.restruct;

import org.apache.commons.lang3.StringUtils;

/**
 * 数据生成状态枚举类
 */
public enum GenerateStatusEnum {

    INIT("INIT", "初始"),
    EXCEPTION("EXCEPTION", "异常"),
    STOP_CUSTOMER_NON_EXISTENT("STOP_CUSTOMER_NON_EXISTENT", "终止-客户不存在"),
    STOP_CASE_NON_EXISTENT("STOP_CASE_NON_EXISTENT", "终止-案件不存在"),
    STOP_SUPPLIER_CONF_ERROR("STOP_SUPPLIER_CONF_ERROR", "终止-供应商配置错误"),
    STOP_PAY_OFF("STOP_PAY_OFF", "终止-入催前已还清"),
    STOP_BILL_NO_FOUND("STOP_BILL_NO_FOUND", "终止-账单不存在"),
    FINISH("FINISH", "已完成");

    private String code;
    private String msg;

    private GenerateStatusEnum(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public GenerateStatusEnum parseByCode(String code) {
        if (StringUtils.isNotBlank(code)) {
            for (GenerateStatusEnum temp : GenerateStatusEnum.values()) {
                if (temp.getCode().equals(code.trim())) {
                    return temp;
                }
            }
        }
        return null;
    }

    public static String getMsgByCode(String code) {
        if (StringUtils.isNotBlank(code)) {
            for (GenerateStatusEnum temp : GenerateStatusEnum.values()) {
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
