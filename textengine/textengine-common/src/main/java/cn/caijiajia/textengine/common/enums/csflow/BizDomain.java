package cn.caijiajia.textengine.common.enums.csflow;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 业务域枚举
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@Getter
public enum BizDomain {

    COLLECTION("COLLECTION", "催收"),
    POST_LOAN("POST_LOAN", "贷后"),
    CREDIT("CREDIT", "授信"),
    MARKETING("MARKETING", "营销"),
    ;

    private final String code;
    private final String desc;
}
