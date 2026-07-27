package cn.caijiajia.aresplus.dto.enums.loan;

import lombok.Getter;

/**
 * @author shijianpeng
 */
@Getter
public enum CollectionStatus {
    /**
     * 入催
     */
    IN("入催"),
    /**
     * 出催
     */
    OUT("出催"),
    ;

    private final String desc;

    CollectionStatus(String desc) {
        this.desc = desc;
    }

}
