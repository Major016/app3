package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * 打标场景
 *
 * @author shijianpeng
 */
@Getter
public enum TagScene {
    /**
     * 案件
     */
    CASE("CASE", "案件"),
    /**
     * 批次
     */
    BATCH("BATCH", "批次"),
    ;

    private final String code;
    private final String desc;

    TagScene(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据Code获取
     *
     * @param code code
     * @return TagScene
     */
    public static TagScene getByCode(String code) {
        for (TagScene tagScene : TagScene.values()) {
            if (tagScene.getCode().equals(code)) {
                return tagScene;
            }
        }
        return null;
    }
}
