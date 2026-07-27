package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * The enum Asset case turn type.
 *
 * @author shijianpeng
 */
@Getter
public enum AssetCaseTurnType {
    /**
     * 类型
     */
    TAG("TAG", "打标"),
    /**
     * 转入
     */
    TURN_IN("TURN_IN", "转入"),
    /**
     * 转出
     */
    TURN_OUT("TURN_OUT", "转出"),
    /**
     * 更改
     */
    CHANGE("CHANGE", "更改");

    private final String code;
    private final String desc;

    AssetCaseTurnType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets by name.
     *
     * @param name the name
     * @return the by name
     */
    public static AssetCaseTurnType getByName(String name) {
        for (AssetCaseTurnType value : AssetCaseTurnType.values()) {
            if (value.name().equals(name)) {
                return value;
            }
        }
        return null;
    }
}
