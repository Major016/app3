package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * 是否有效
 *
 * @author shijianpeng
 */
@Getter
public enum DeleteStatus {
    /**
     * 有效
     */
    NOT_DELETE(0, "有效"),
    /**
     * 失效
     */
    DELETE(1, "失效"),
    ;

    private final Integer code;
    private final String desc;

    DeleteStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
