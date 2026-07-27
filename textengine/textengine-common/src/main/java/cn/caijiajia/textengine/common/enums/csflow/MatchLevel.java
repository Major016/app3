package cn.caijiajia.textengine.common.enums.csflow;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 匹配级别枚举
 * 用于条件评估和意图匹配事件
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@Getter
public enum MatchLevel {

    EXACT("EXACT", "精确匹配"),
    CONTAINS("CONTAINS", "模糊匹配"),
    NONE("NONE", "未匹配"),
    ;

    private final String code;
    private final String desc;
}
