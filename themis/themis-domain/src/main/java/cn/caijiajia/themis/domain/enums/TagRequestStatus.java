package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * 打标状态
 *
 * @author shijianpeng
 */
@Getter
public enum TagRequestStatus {
    /**
     * 处理中
     */
    PENDING("PENDING", "处理中"),
    /**
     * 完成
     */
    DONE("DONE", "完成"),
    ;

    private final String code;
    private final String desc;

    TagRequestStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
