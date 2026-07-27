package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * 用户状态
 *
 * @author shijianpeng
 */
@Getter
public enum UserStatus {
    /**
     * 用户状态
     */
    ONTHEJOB("ONTHEJOB", "在职"),
    DIMISSION("DIMISSION", "离职");

    private final String code;
    private final String desc;

    UserStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
