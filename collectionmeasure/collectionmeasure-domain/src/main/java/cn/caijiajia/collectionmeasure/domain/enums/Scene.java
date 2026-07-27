package cn.caijiajia.collectionmeasure.domain.enums;

import lombok.Getter;

/**
 * 使用场景
 *
 * @author shijianpeng
 */
@Getter
public enum Scene {
    /**
     * 贷后绩效
     */
    dhjx1("dhjx1", "贷后绩效"),
    /**
     * 贷后计费
     */
    dhjf("dhjf", "贷后计费"),
    /**
     * 贷后徽章
     */
    dhhz("dhhz", "贷后徽章");

    /**
     * code
     */
    private final String code;
    /**
     * desc
     */
    private final String desc;

    Scene(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
