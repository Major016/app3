package cn.fintecher.fplms.common.enums;

import lombok.Getter;

/**
 * 登录方式
 *
 * @author shijianpeng
 */
@Getter
public enum LoginWay implements EnumMessage {
    /**
     * 人脸
     */
    FACE("FACE", "人脸"),
    /**
     * 人脸及密码
     */
    FACE_OR_PASSWORD("FACE_OR_PASSWORD", "人脸及密码");

    private final String code;
    private final String desc;

    LoginWay(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
