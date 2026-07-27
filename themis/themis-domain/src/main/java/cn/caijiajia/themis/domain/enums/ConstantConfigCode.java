package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * ConstantConfigCode
 *
 * @author shijianpeng
 */
@Getter
public enum ConstantConfigCode {
    /**
     * ConstantConfigCode
     */
    COLLECTION_HAND_12("collectionHand_12", "诉讼");

    private final String code;
    private final String desc;

    ConstantConfigCode(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
