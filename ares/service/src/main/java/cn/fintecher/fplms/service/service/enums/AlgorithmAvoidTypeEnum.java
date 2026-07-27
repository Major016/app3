package cn.fintecher.fplms.service.service.enums;

import cn.caijiajia.mvc.exceptions.CjjClientException;

import java.util.Objects;

/**
 * 算法规避类型枚举
 */
public enum AlgorithmAvoidTypeEnum {

    NOT("NOT", "不规避"),
    AVOID_PRE("AVOID_PRE", "前手规避"),
    ;

    private String type;
    private String desc;

    AlgorithmAvoidTypeEnum(String type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public String getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }

    public static AlgorithmAvoidTypeEnum findByType(String type) {
        for (AlgorithmAvoidTypeEnum e : AlgorithmAvoidTypeEnum.values()) {
            if (Objects.equals(e.getType(), type)) {
                return e;
            }
        }
        throw new CjjClientException(500, "错误的算法规避配置类型");
    }
}
