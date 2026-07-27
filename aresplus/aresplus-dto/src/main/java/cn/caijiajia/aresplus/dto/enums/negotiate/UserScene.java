package cn.caijiajia.aresplus.dto.enums.negotiate;

import cn.caijiajia.collectionbase.enums.DepartmentType;
import lombok.Getter;

/**
 * 协商还款催收场景
 *
 * @author shijianpeng
 */
@Getter
public enum UserScene {
    /**
     * 协商还款催收场景
     */
    INNER("INNER", "内催"),
    OUTER("OUTER", "委外"),
    ;

    private final String code;
    private final String desc;

    UserScene(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 获取当前用户场景
     *
     * @param departmentType departmentType
     * @return String
     */
    public static UserScene getUserScene(DepartmentType departmentType) {
        if (DepartmentType.TEL.equals(departmentType)) {
            return UserScene.INNER;
        }
        if (DepartmentType.OUTER.equals(departmentType)) {
            return UserScene.OUTER;
        }
        return null;
    }
}
