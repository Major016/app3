package cn.caijiajia.aresplus.dto.enums;

import lombok.Getter;

/**
 * 删除状态
 *
 * @author shijianpeng
 */
@Getter
public enum DeleteStatus {
    /**
     * 删除状态
     */
    NO(0, "未删除"),
    YES(1, "删除"),
    ;

    private final Integer code;
    private final String desc;

    DeleteStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
