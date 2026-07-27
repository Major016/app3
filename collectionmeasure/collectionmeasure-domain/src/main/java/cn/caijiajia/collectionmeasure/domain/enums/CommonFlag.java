package cn.caijiajia.collectionmeasure.domain.enums;

import lombok.Getter;

/**
 * CommonFlag
 *
 * @author shijianpeng
 */
@Getter
public enum CommonFlag {
    /**
     * 是
     */
    YES("1", 1, "是"),
    /**
     * 否
     */
    NO("0", 0, "否"),
    ;

    private final String code;
    private final Integer codeIntValue;
    private final String desc;

    CommonFlag(String code, Integer codeIntValue, String desc) {
        this.code = code;
        this.codeIntValue = codeIntValue;
        this.desc = desc;
    }

}
