package cn.caijiajia.aresplus.dto.enums;

import lombok.Getter;

/**
 * 照片类型
 *
 * @author shijianpeng
 */
@Getter
public enum PhotoType {
    /**
     * 比对源照片
     */
    COMPARISON("COMPARISON", "比对源照片"),
    /**
     * 返回的活体照片
     */
    RETURN("RETURN", "返回的活体照片");

    private final String code;
    private final String desc;

    PhotoType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}