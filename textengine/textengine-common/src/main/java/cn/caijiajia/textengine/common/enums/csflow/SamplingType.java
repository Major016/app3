package cn.caijiajia.textengine.common.enums.csflow;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 采样类型枚举
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@Getter
public enum SamplingType {

    RATIO("RATIO", "按比例"),
    COUNT("COUNT", "按条数"),
    ;

    private final String code;
    private final String desc;
}
