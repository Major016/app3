package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * 生成方式
 *
 * @author shijianpeng
 */
@Getter
public enum GenerateWay {
    /**
     * 自动
     */
    AUTO("AUTO", "自动"),
    /**
     * 手动推送
     */
    MANUAL("MANUAL", "手动推送"),
    /**
     * 手动打包
     */
    MANUAL_PACKET("MANUAL_PACKET", "手动打包"),
    /**
     * 补充材料自动推送
     */
    SUPPLEMENT_AUTO("SUPPLEMENT_AUTO", "补充材料自动推送");

    private final String code;
    private final String desc;

    GenerateWay(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据code获取枚举
     *
     * @param code 生成方式
     * @return GenerateWay
     */
    public static GenerateWay getByCode(String code) {
        for (GenerateWay generateWay : GenerateWay.values()) {
            if (generateWay.getCode().equals(code)) {
                return generateWay;
            }
        }
        return null;
    }
}
