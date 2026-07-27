package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * 流转动作
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/5
 */
@Getter
public enum LawCaseTurnAction {
    /**
     * 动作
     */
    LITIGATION("LITIGATION", "诉讼中"),
    /**
     * 诉讼撤销
     */
    LITIGATION_REVERT("LITIGATION_REVERT", "诉讼撤销"),
    /**
     * 委案
     */
    ENTRUST("ENTRUST", "委案"),
    /**
     * 分配
     */
    ALLOCATE("ALLOCATE", "分配"),
    /**
     * 系统回收
     */
    AUTO_RECYCLE("AUTO_RECYCLE", "系统回收"),
    /**
     * 手动回收
     */
    MANUAL_RECYCLE("MANUAL_RECYCLE", "手动回收"),
    /**
     * 留案
     */
    LEAVE("LEAVE", "留案"),
    /**
     * 剔除
     */
    ELIMINATE("ELIMINATE", "剔除");

    private final String code;
    private final String desc;

    LawCaseTurnAction(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets by name.
     *
     * @param name the name
     * @return the by name
     */
    public static LawCaseTurnAction getByName(String name) {
        for (LawCaseTurnAction value : LawCaseTurnAction.values()) {
            if (value.name().equals(name)) {
                return value;
            }
        }
        return null;
    }

}
