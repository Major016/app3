package cn.caijiajia.aresjob.enums;


import cn.caijiajia.mvc.exceptions.CjjClientException;

import java.util.Objects;

/**
 * 算法金额类型枚举
 * 注意：截止到目前，自动委外算法暂不支持OVERDUE_PRINCIPAL(逾期总本金)这个类型进行分案
 */
public enum AlgorithmAmountTypeEnum {

    TOTAL_AMOUNT("TOTAL_AMOUNT", "欠款总金额"),
    OVERDUE_AMOUNT("OVERDUE_AMOUNT", "逾期总金额"),
    OVERDUE_PRINCIPAL("OVERDUE_PRINCIPAL","逾期总本金"),
    TOTAL_UNPAID_PRINCIPAL("TOTAL_UNPAID_PRINCIPAL","欠款总本金")
    ;
    private String type;
    private String desc;

    AlgorithmAmountTypeEnum(String type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public String getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }

    public static AlgorithmAmountTypeEnum findByType(String type) {
        for (AlgorithmAmountTypeEnum e : AlgorithmAmountTypeEnum.values()) {
            if (Objects.equals(e.getType(), type)) {
                return e;
            }
        }
        throw new CjjClientException(500, "错误的算法金额类型");
    }

}
