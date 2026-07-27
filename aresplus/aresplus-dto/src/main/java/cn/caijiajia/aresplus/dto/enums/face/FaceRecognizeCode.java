package cn.caijiajia.aresplus.dto.enums.face;

import lombok.Getter;

/**
 * FaceRecognizeCode
 *
 * @author shijianpeng
 */
@Getter
public enum FaceRecognizeCode {
    /**
     * 认证成功
     */
    SUC("0", "认证成功");

    private final String code;
    private final String msg;

    FaceRecognizeCode(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}