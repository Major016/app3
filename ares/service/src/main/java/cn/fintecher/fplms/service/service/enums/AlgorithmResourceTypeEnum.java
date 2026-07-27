package cn.fintecher.fplms.service.service.enums;

import cn.caijiajia.mvc.exceptions.CjjClientException;

import java.util.Objects;

/**
 * Copyright (C), 2022, 数禾科技
 * FileName: ResourceTypeEnum
 *
 * @author: feiyang.duan
 * @date: 2022/8/23 6:38 PM
 * @description: 算法资源配置枚举
 */
public enum AlgorithmResourceTypeEnum {
    HANDLE("DEFAULT","经办系数"),
    DEPARTMENT("DEPARTMENT", "机构总系数"),
    CONFIG_BY_MANUAL("CONFIG_BY_MANUAL", "手工配置"),
    ;
    private String type;
    private String desc;

    AlgorithmResourceTypeEnum(String type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public String getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }

    public static AlgorithmResourceTypeEnum findByType(String type) {
        for (AlgorithmResourceTypeEnum e : AlgorithmResourceTypeEnum.values()) {
            if (Objects.equals(e.getType(), type)) {
                return e;
            }
        }
        throw new CjjClientException(500, "错误的算法资源配置类型");
    }
}
