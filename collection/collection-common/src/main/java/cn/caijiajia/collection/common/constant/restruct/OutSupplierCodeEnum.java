package cn.caijiajia.collection.common.constant.restruct;

import org.apache.commons.lang3.StringUtils;

/**
 * 委外供应商编码枚举类
 */
public enum OutSupplierCodeEnum {

    KUN_LI("kun_li", "鲲鲤"),
    TENCENT_AI("tencent_ai", "腾讯云AI"),
    WO_YANG("wo_yang", "沃泱"),
    MASHANG_AI("mashang_ai", "马上AI");

    private String code;
    private String msg;

    private OutSupplierCodeEnum(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public OutSupplierCodeEnum parseByCode(String code) {
        if (StringUtils.isNotBlank(code)) {
            for (OutSupplierCodeEnum temp : OutSupplierCodeEnum.values()) {
                if (temp.getCode().equals(code.trim())) {
                    return temp;
                }
            }
        }
        return null;
    }

    public static String getMsgByCode(String code) {
        if (StringUtils.isNotBlank(code)) {
            for (OutSupplierCodeEnum temp : OutSupplierCodeEnum.values()) {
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
