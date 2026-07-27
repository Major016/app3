package cn.caijiajia.aresplus.dto.enums;

import lombok.Getter;

/**
 * Type
 *
 * @author shijianpeng
 */
@Getter
public enum PoolType {
    /**
     * 个人
     */
    PERSONAL(1),
    /**
     * 团队
     */
    TEAM(2)
    ;

    private final Integer code;

    PoolType(Integer code) {
        this.code = code;
    }
}
