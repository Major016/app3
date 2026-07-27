package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * The enum Asset case turn action.
 *
 * @author shijianpeng
 */
@Getter
public enum AssetCaseTurnAction {
    /**
     * 打包
     */
    PACKET("PACKET", "打包"),
    /**
     * 待出让（封包）
     */
    TAG_PRE_SOLD("TAG_PRE_SOLD", "待出让（封包）"),
    /**
     * 出让
     */
    TAG_SOLD("TAG_SOLD", "出让"),
    /**
     * 剔除
     */
    ELIMINATE("ELIMINATE", "剔除"),
    /**
     * 待出让撤销
     */
    TAG_PRE_SOLD_REVERT("TAG_PRE_SOLD_REVERT", "待出让撤销"),
    ;

    private final String code;
    private final String desc;

    AssetCaseTurnAction(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets by name.
     *
     * @param name the name
     * @return the by name
     */
    public static AssetCaseTurnAction getByName(String name) {
        for (AssetCaseTurnAction value : AssetCaseTurnAction.values()) {
            if (value.name().equals(name)) {
                return value;
            }
        }
        return null;
    }

}
