package cn.caijiajia.collectionmeasure.domain.enums;

import lombok.Getter;

import java.util.Objects;
import java.util.stream.Stream;

/**
 * @author Vinson
 * @description: 指标来源枚举
 * @date 2023/7/24 11:27
 */
@Getter
public enum IndexSourceEnum {
    /**
     * 指标来源
     */
    JX_KB("JX_KB", "绩效宽表", "kb"),
    METRIC_SYS("METRIC_SYS", "指标中心", "ms"),
    SYSTEM("SYSTEM", "衍生指标", "jx"),
    JX_BASE("JX_BASE", "绩效base", "bs"),
    JX_JCKF("JX_JCKF", "奖惩扣罚","jc"),
    JX_MB("JX_MB", "队列目标", "mb"),
    ;

    private final String code;

    private final String desc;
    // 缩略代码
    private final String abbr;

    IndexSourceEnum(String code, String desc, String abbr) {
        this.code = code;
        this.desc = desc;
        this.abbr = abbr;
    }

    public static IndexSourceEnum getByCode(String code) {
        return Stream.of(IndexSourceEnum.values()).filter(sourceEnum -> Objects.equals(code, sourceEnum.getCode()))
                .findFirst().orElse(null);
    }
}


